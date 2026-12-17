package com.cineverse.pattern.observer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cineverse.util.PatternTraceLogger;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class BookingEventManagerTest {

    @Test
    void notifyObserversFansOutToAllThreeObservers() {
        BookingEventManager manager = new BookingEventManager();
        LiveSeatBroadcastObserver live = new LiveSeatBroadcastObserver();
        WaitlistNotificationObserver waitlist = new WaitlistNotificationObserver();
        AnalyticsAuditObserver analytics = new AnalyticsAuditObserver();
        List<BookingEvent> received = new ArrayList<>();
        live.addListener(received::add);
        waitlist.join("show-1", "waiting-session");
        manager.subscribe(live);
        manager.subscribe(waitlist);
        manager.subscribe(analytics);

        manager.notifyObservers(BookingEvent.of(BookingEventType.SEAT_HELD, "show-1", "s1", "held"));
        manager.notifyObservers(BookingEvent.of(BookingEventType.BOOKING_CONFIRMED, "show-1", "s1", "confirmed"));
        manager.notifyObservers(BookingEvent.of(BookingEventType.SEAT_RELEASED, "show-1", "s1", "released"));

        assertEquals(3, received.size());
        assertEquals(1, analytics.snapshot().holds());
        assertEquals(1, analytics.snapshot().bookings());
        assertEquals(1, waitlist.drainAlerts("waiting-session").size());
    }

    @Test
    void unsubscribedObserverReceivesNothing() {
        BookingEventManager manager = new BookingEventManager();
        AnalyticsAuditObserver analytics = new AnalyticsAuditObserver();
        manager.subscribe(analytics);
        manager.subscribe(analytics);
        assertEquals(1, manager.observerCount());

        manager.unsubscribe(analytics);
        manager.unsubscribe(null);
        manager.unsubscribe(new AnalyticsAuditObserver());

        manager.notifyObservers(BookingEvent.of(BookingEventType.SEAT_HELD, "show-1", "s1", "held"));

        assertEquals(0, manager.observerCount());
        assertEquals(0, analytics.snapshot().holds());
    }

    @Test
    void failingObserverIncludingAnonymousClassAndNullMessageDoesNotBlockOthers() {
        BookingEventManager manager = new BookingEventManager();
        AnalyticsAuditObserver analytics = new AnalyticsAuditObserver();
        manager.subscribe(new BookingObserver() {
            @Override
            public void onBookingEvent(BookingEvent event) {
                throw new IllegalStateException();
            }
        });
        manager.subscribe(analytics);

        manager.notifyObservers(BookingEvent.of(BookingEventType.SEAT_HELD, "show-1", "s1", "held"));

        assertEquals(1, analytics.snapshot().holds());
    }

    @Test
    void bookingEventValidatesAndNormalizesFields() {
        BookingEvent event = new BookingEvent(
                BookingEventType.SEAT_HELD, "  show-1  ", "   ", "  seat held  ", Instant.EPOCH);

        assertEquals("show-1", event.showtimeId());
        assertNull(event.sessionId());
        assertEquals("seat held", event.message());

        assertThrows(NullPointerException.class,
                () -> BookingEvent.of(null, "show-1", "s1", "held"));
        assertThrows(IllegalArgumentException.class,
                () -> BookingEvent.of(BookingEventType.SEAT_HELD, "  ", "s1", "held"));
        assertThrows(IllegalArgumentException.class,
                () -> BookingEvent.of(BookingEventType.SEAT_HELD, "show-1", "s1", " "));
    }

    @Test
    void liveSeatBroadcastDeduplicatesAndRemovesBrokenListeners() {
        LiveSeatBroadcastObserver live = new LiveSeatBroadcastObserver();
        List<BookingEvent> received = new ArrayList<>();
        java.util.function.Consumer<BookingEvent> healthy = received::add;
        java.util.function.Consumer<BookingEvent> broken = e -> {
            throw new RuntimeException("disconnected");
        };

        live.addListener(healthy);
        live.addListener(healthy);
        live.addListener(broken);
        assertEquals(2, live.listenerCount());

        BookingEvent event = BookingEvent.of(BookingEventType.SEAT_HELD, "show-1", "s1", "held");
        live.onBookingEvent(event);

        assertEquals(List.of(event), received);
        assertEquals(1, live.listenerCount());

        live.removeListener(healthy);
        assertEquals(0, live.listenerCount());
    }

    @Test
    void waitlistAlertsOnSeatReleasedAndBookingCancelledAndTrimsIds() {
        WaitlistNotificationObserver waitlist = new WaitlistNotificationObserver();

        assertTrue(waitlist.join(" show-1 ", " s-wait "));
        assertFalse(waitlist.join("show-1", "s-wait"));
        assertTrue(waitlist.join("show-1", "s-actor"));
        assertEquals(2, waitlist.waitlistSize(" show-1 "));

        waitlist.onBookingEvent(BookingEvent.of(BookingEventType.SEAT_RELEASED, "show-1", "s-actor", "released"));
        waitlist.onBookingEvent(BookingEvent.of(BookingEventType.BOOKING_CANCELLED, "show-1", "s-actor", "cancelled"));

        assertEquals(2, waitlist.drainAlerts(" s-wait ").size());
        assertTrue(waitlist.drainAlerts("s-wait").isEmpty());
        assertTrue(waitlist.drainAlerts("s-actor").isEmpty());

        assertTrue(waitlist.leave(" show-1 ", " s-wait "));
        assertTrue(waitlist.leave("show-1", "s-actor"));
        assertFalse(waitlist.leave("show-1", "s-actor"));
        assertEquals(0, waitlist.waitlistSize("show-1"));
        assertTrue(waitlist.drainAlerts(null).isEmpty());

        assertThrows(IllegalArgumentException.class, () -> waitlist.join(" ", "s1"));
        assertThrows(IllegalArgumentException.class, () -> waitlist.join("show-1", " "));
    }

    @Test
    void analyticsTracksCountsAndRevenueIncludingRefunds() {
        AnalyticsAuditObserver analytics = new AnalyticsAuditObserver();

        analytics.onBookingEvent(BookingEvent.of(BookingEventType.SEAT_HELD, "show-1", "s1", "held"));
        analytics.onBookingEvent(BookingEvent.of(BookingEventType.BOOKING_CONFIRMED, "show-1", "s1", "booked"));
        analytics.onBookingEvent(BookingEvent.of(BookingEventType.BOOKING_CANCELLED, "show-1", "s1", "cancelled"));
        analytics.onBookingEvent(BookingEvent.of(BookingEventType.SEAT_RELEASED, "show-1", "s1", "released"));
        analytics.onBookingEvent(BookingEvent.of(BookingEventType.WAITLIST_ALERT, "show-1", null, "alert"));

        analytics.recordRevenue(new BigDecimal("25.50"));
        analytics.recordRevenue(-5.50);

        AnalyticsAuditObserver.Snapshot snapshot = analytics.snapshot();
        assertEquals(1, snapshot.holds());
        assertEquals(1, snapshot.bookings());
        assertEquals(1, snapshot.cancellations());
        assertEquals(0, new BigDecimal("20.00").compareTo(snapshot.revenue()));

        assertThrows(IllegalArgumentException.class, () -> analytics.recordRevenue(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> analytics.recordRevenue(Double.POSITIVE_INFINITY));
    }

    @Test
    void observerActionsRecordPatternTraces() {
        PatternTraceLogger logger = PatternTraceLogger.getInstance();
        // Compare sequence numbers: the shared buffer stops growing once it is full.
        long before = logger.record("Test", "BookingEventManagerTest", "marker").sequence();

        BookingEventManager manager = new BookingEventManager();
        AnalyticsAuditObserver analytics = new AnalyticsAuditObserver();
        manager.subscribe(analytics);
        manager.notifyObservers(BookingEvent.of(BookingEventType.BOOKING_CONFIRMED, "show-9", "s9", "booked"));

        List<PatternTraceLogger.TraceEntry> entries = logger.getRecentEntries();
        assertTrue(entries.stream().anyMatch(
                entry -> entry.sequence() > before && "Observer".equals(entry.pattern())));
    }
}
