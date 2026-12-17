package com.cineverse.util;

import com.cineverse.model.SeatTier;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link SeatTier}, {@link JsonUtil}, and {@link PatternTraceLogger}.
 */
class CorePrimitivesTest {

    private record TimeHolder(Instant timestamp, LocalDateTime scheduledAt) {
    }

    @Test
    @DisplayName("SeatTier resolves labels case-insensitively and exposes multipliers")
    void seatTierResolutionAndMultipliers() {
        assertEquals(SeatTier.STANDARD, SeatTier.fromLabel("standard"));
        assertEquals(SeatTier.VIP_RECLINER, SeatTier.fromLabel("vip-recliner"));
        assertEquals(SeatTier.VIP_RECLINER, SeatTier.fromLabel("VIP Recliner"));
        assertEquals(SeatTier.ACCESSIBLE, SeatTier.fromLabel("Accessible"));
        assertEquals(SeatTier.COUPLE, SeatTier.fromLabel("Couple Loveseat"));

        assertEquals(1.00, SeatTier.STANDARD.getPriceMultiplier(), 0.001);
        assertEquals(1.35, SeatTier.VIP_RECLINER.getPriceMultiplier(), 0.001);
        assertEquals(1.50, SeatTier.COUPLE.getPriceMultiplier(), 0.001);

        assertThrows(IllegalArgumentException.class, () -> SeatTier.fromLabel(null));
        assertThrows(IllegalArgumentException.class, () -> SeatTier.fromLabel(" "));
        assertThrows(IllegalArgumentException.class, () -> SeatTier.fromLabel("BALCONY"));
    }

    @Test
    @DisplayName("JsonUtil serializes Instant and LocalDateTime and reads fields strictly")
    void jsonUtilRoundTripAndValidation() {
        Instant now = Instant.parse("2026-12-09T13:30:00Z");
        LocalDateTime show = LocalDateTime.of(2026, 12, 10, 20, 15);
        String serialized = JsonUtil.toJson(new TimeHolder(now, show));
        JsonObject written = JsonUtil.parseObject(serialized);
        assertEquals("2026-12-09T13:30:00Z", JsonUtil.requiredString(written, "timestamp"));
        assertEquals("2026-12-10T20:15", JsonUtil.requiredString(written, "scheduledAt"));

        JsonObject obj = JsonUtil.parseObject("""
                {"sessionId":"  S-1 ","ttl":300,"price":120.5,"seats":["A1"," A2 "],"note":null}
                """);
        assertEquals("S-1", JsonUtil.requiredString(obj, "sessionId"));
        assertNull(JsonUtil.optionalString(obj, "note"));
        assertEquals(300, JsonUtil.requiredInt(obj, "ttl"));
        assertEquals(List.of(), JsonUtil.optionalStringList(obj, "missing"));
        assertEquals(120.5, JsonUtil.requiredDouble(obj, "price"), 0.001);
        assertEquals(List.of("A1", "A2"), JsonUtil.requiredStringList(obj, "seats"));

        assertThrows(IllegalArgumentException.class, () -> JsonUtil.parseObject("[]"));
        assertThrows(IllegalArgumentException.class, () -> JsonUtil.parseObject("{bad"));
        assertThrows(IllegalArgumentException.class, () -> JsonUtil.requiredString(obj, "ttl"));
        assertThrows(IllegalArgumentException.class, () -> JsonUtil.requiredInt(obj, "price"));
        assertThrows(IllegalArgumentException.class,
                () -> JsonUtil.requiredStringList(JsonUtil.parseObject("{\"seats\":[]}"), "seats"));
    }

    @Test
    @DisplayName("PatternTraceLogger evicts oldest entries at capacity and handles concurrent writes")
    void patternTraceLoggerRingBufferAndConcurrency() throws InterruptedException {
        assertSame(PatternTraceLogger.getInstance(), PatternTraceLogger.getInstance());
        assertThrows(IllegalArgumentException.class, () -> new PatternTraceLogger(0));

        PatternTraceLogger logger = new PatternTraceLogger(3);
        logger.record("State", "AvailableState", "Hold A1");
        logger.record("State", "HeldState", "Confirm A1");
        logger.record("Singleton", "TicketBookingSystem", "Lookup ST-001");
        logger.record("Factory", "MovieFactory", "Create MV-009");

        assertEquals(3, logger.size());
        List<PatternTraceLogger.TraceEntry> recent = logger.getRecentEntries();
        assertEquals("Confirm A1", recent.get(0).message());
        assertEquals("Create MV-009", recent.get(2).message());
        assertEquals(2, logger.getRecentEntries(2).size());
        assertEquals(0, logger.getRecentEntries(0).size());

        logger.clear();
        assertEquals(0, logger.size());

        PatternTraceLogger concurrentLogger = new PatternTraceLogger(50);
        int threads = 8;
        int perThread = 20;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(1);
        for (int t = 0; t < threads; t++) {
            final int worker = t;
            pool.submit(() -> {
                try {
                    latch.await();
                    for (int i = 0; i < perThread; i++) {
                        concurrentLogger.record("State", "Worker-" + worker, "Event " + i);
                    }
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        latch.countDown();
        pool.shutdown();
        assertTrue(pool.awaitTermination(5, TimeUnit.SECONDS));
        assertEquals(50, concurrentLogger.size());
    }
}
