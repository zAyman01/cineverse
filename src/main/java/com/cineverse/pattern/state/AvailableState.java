package com.cineverse.pattern.state;

import com.cineverse.model.Seat;

/**
 * Nobody holds or booked the seat. It can only be held.
 */
// [Pattern: State - ConcreteState] AVAILABLE: hold moves the seat to HELD.
public class AvailableState implements SeatState {

    /** Name of this state. */
    public static final String NAME = "AVAILABLE";

    /** {@inheritDoc} */
    @Override
    public String getStateName() {
        return NAME;
    }

    /** Holds the seat for the session and moves it to {@link HeldState}. */
    @Override
    public void hold(Seat seat, String sessionId, long ttlSeconds) {
        seat.assignHold(sessionId, seat.now().plusSeconds(ttlSeconds));
        seat.changeState(new HeldState(), "held by session " + sessionId + " for " + ttlSeconds + "s");
    }

    /** Not allowed: there is no hold to release. */
    @Override
    public void release(Seat seat, String sessionId) {
        throw new IllegalStateException("Seat " + seat.getSeatId() + " is already available");
    }

    /** Not allowed: the seat must be held first. */
    @Override
    public void confirmBooking(Seat seat, String sessionId) {
        throw new IllegalStateException("Seat " + seat.getSeatId() + " must be held before booking");
    }

    /** Not allowed: there is no booking to cancel. */
    @Override
    public void cancelBooking(Seat seat) {
        throw new IllegalStateException("Seat " + seat.getSeatId() + " is not booked");
    }
}
