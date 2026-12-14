package com.cineverse.pattern.observer;

/**
 * Kinds of booking lifecycle events published through the Observer pattern.
 */
public enum BookingEventType {
    SEAT_HELD,
    SEAT_RELEASED,
    BOOKING_CONFIRMED,
    BOOKING_CANCELLED,
    WAITLIST_ALERT
}
