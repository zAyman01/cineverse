
package com.cineverse.pattern.strategy;

import com.cineverse.model.SeatTier;
import com.cineverse.util.PatternTraceLogger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PricingStrategyTraceTest {

    private final PatternTraceLogger logger =
            PatternTraceLogger.getInstance();

    @BeforeEach
    void clearTraceLog() {
        logger.clear();
    }

    @Test
    void shouldRecordStandardPricingExecution() {
        StandardPricingStrategy strategy =
                new StandardPricingStrategy();

        strategy.calculateSeatPrice(
                100.0,
                1.0,
                SeatTier.STANDARD
        );

        PatternTraceLogger.TraceEntry entry =
                logger.getRecentEntries(1).get(0);

        assertEquals("Strategy", entry.pattern());
        assertEquals("StandardPricingStrategy", entry.role());
        assertTrue(entry.message().contains("100.0"));
        assertTrue(entry.message().contains("150.0"));
    }

    @Test
    void shouldRecordMatineePricingExecution() {
        MatineePricingStrategy strategy =
                new MatineePricingStrategy(0.20);

        strategy.calculateSeatPrice(
                100.0,
                1.0,
                SeatTier.STANDARD
        );

        PatternTraceLogger.TraceEntry entry =
                logger.getRecentEntries(1).get(0);

        assertEquals("MatineePricingStrategy", entry.role());
        assertTrue(entry.message().contains("discountRate"));
        assertTrue(entry.message().contains("80.0"));
    }

    @Test
    void shouldRecordWeekendSurgeExecution() {
        WeekendSurgePricingStrategy strategy =
                new WeekendSurgePricingStrategy(0.25);

        strategy.calculateSeatPrice(
                100.0,
                1.0,
                SeatTier.STANDARD
        );

        PatternTraceLogger.TraceEntry entry =
                logger.getRecentEntries(1).get(0);

        assertEquals("WeekendSurgePricingStrategy", entry.role());
        assertTrue(entry.message().contains("surgeRate"));
        assertTrue(entry.message().contains("125.0"));
    }

    @Test
    void shouldRecordStudentDiscountExecution() {
        StudentDiscountStrategy strategy =
                new StudentDiscountStrategy(0.15);

        strategy.calculateSeatPrice(
                100.0,
                1.0,
                SeatTier.STANDARD
        );

        PatternTraceLogger.TraceEntry entry =
                logger.getRecentEntries(1).get(0);

        assertEquals("StudentDiscountStrategy", entry.role());
        assertTrue(entry.message().contains("discountRate"));
        assertTrue(entry.message().contains("85.0"));
    }

    @Test
    void shouldRecordLoyaltyPricingExecution() {
        LoyaltyPricingStrategy strategy =
                new LoyaltyPricingStrategy(0.10);

        strategy.calculateSeatPrice(
                100.0,
                1.0,
                SeatTier.STANDARD
        );

        PatternTraceLogger.TraceEntry entry =
                logger.getRecentEntries(1).get(0);

        assertEquals("LoyaltyPricingStrategy", entry.role());
        assertTrue(entry.message().contains("discountRate"));
        assertTrue(entry.message().contains("90.0"));
    }
}
