package com.cineverse.pattern.observer;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
        manager.unsubscribe(analytics);

        manager.notifyObservers(BookingEvent.of(BookingEventType.SEAT_HELD, "show-1", "s1", "held"));

        assertEquals(0, manager.observerCount());
        assertEquals(0, analytics.snapshot().holds());
    }

    @Test
    void failingObserverDoesNotBlockOthers() {
        BookingEventManager manager = new BookingEventManager();
        AnalyticsAuditObserver analytics = new AnalyticsAuditObserver();
        manager.subscribe(event -> {
            throw new IllegalStateException("boom");
        });
        manager.subscribe(analytics);

        manager.notifyObservers(BookingEvent.of(BookingEventType.SEAT_HELD, "show-1", "s1", "held"));

        assertEquals(1, analytics.snapshot().holds());
    }
}
