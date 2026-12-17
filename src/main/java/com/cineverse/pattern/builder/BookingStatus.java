package com.cineverse.pattern.builder;

/**
 * Lifecycle status of a reservation managed by {@link Booking}.
 */
public enum BookingStatus {
    /** Created, but not confirmed yet. */
    PENDING,
    /** Accepted reservation. */
    CONFIRMED,
    /** Final state; a cancelled booking cannot be confirmed again. */
    CANCELLED
}
