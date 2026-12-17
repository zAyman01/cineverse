package com.cineverse.pattern.observer;

/**
 * Kinds of booking lifecycle events published through the Observer pattern.
 */
// [Pattern: Observer - EventType] Categorizes booking lifecycle notifications.
public enum BookingEventType {
    /** A session placed a timed hold on one or more seats. */
    SEAT_HELD,
    /** A session gave up its hold, so the seats are available again. */
    SEAT_RELEASED,
    /** Held seats were paid for and booked. */
    BOOKING_CONFIRMED,
    /** A paid booking was cancelled and its seats are available again. */
    BOOKING_CANCELLED,
    /** Seats became available for a showtime that has waiting sessions. */
    WAITLIST_ALERT
}
