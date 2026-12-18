package com.cineverse.pattern.state;

import com.cineverse.model.Seat;

/**
 * What can be done with a {@link Seat} in one of its states. Each state allows some actions and
 * rejects the others with {@link IllegalStateException}.
 *
 * <p>{@link Seat} checks the session and duration first, so the states only decide what is allowed.
 */
// [Pattern: State - State] Implemented by AvailableState, HeldState and BookedState.
public interface SeatState {

    /**
     * Returns the name of this state.
     *
     * @return {@code "AVAILABLE"}, {@code "HELD"} or {@code "BOOKED"}
     */
    String getStateName();

    /**
     * Reserves the seat for a session, or renews its hold.
     *
     * @param seat       seat to change
     * @param sessionId  session that wants the seat
     * @param ttlSeconds how long the hold lasts, in seconds
     */
    void hold(Seat seat, String sessionId, long ttlSeconds);

    /**
     * Gives up a hold.
     *
     * @param seat      seat to change
     * @param sessionId session that asks for the release
     */
    void release(Seat seat, String sessionId);

    /**
     * Turns a hold into a booking.
     *
     * @param seat      seat to change
     * @param sessionId session that confirms the booking
     */
    void confirmBooking(Seat seat, String sessionId);

    /**
     * Cancels a booking.
     *
     * @param seat seat to change
     */
    void cancelBooking(Seat seat);
}
