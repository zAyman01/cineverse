package com.cineverse.pattern.state;

import com.cineverse.model.Seat;

/**
 * State contract defining lifecycle operations for a cinema {@link Seat}.
 */
// [Pattern: State - State] Encapsulates state-specific seat transitions (Available, Held, Booked).
public interface SeatState {

    /**
     * Returns the canonical name of this seat state (e.g., {@code "AVAILABLE"}).
     *
     * @return state name
     */
    String getStateName();

    /**
     * Attempts to place or refresh a temporary hold on the seat for a user session.
     *
     * @param seat       target seat context
     * @param sessionId  owning user session identifier
     * @param ttlSeconds hold duration in seconds, must be positive
     */
    void hold(Seat seat, String sessionId, long ttlSeconds);

    /**
     * Attempts to release a temporary hold on the seat.
     *
     * @param seat      target seat context
     * @param sessionId session identifier requesting the release
     */
    void release(Seat seat, String sessionId);

    /**
     * Attempts to confirm a permanent booking for a held seat.
     *
     * @param seat      target seat context
     * @param sessionId session identifier confirming the booking
     */
    void confirmBooking(Seat seat, String sessionId);

    /**
     * Attempts to cancel a confirmed booking and return the seat to availability.
     *
     * @param seat target seat context
     */
    void cancelBooking(Seat seat);
}
