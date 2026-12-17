package com.cineverse.pattern.state;

import com.cineverse.model.Seat;

/**
 * One session holds the seat for a limited time. Only that session can renew, release or book it.
 */
// [Pattern: State - ConcreteState] HELD: release moves the seat to AVAILABLE, confirm to BOOKED.
public class HeldState implements SeatState {

    /** Name of this state. */
    public static final String NAME = "HELD";

    /** {@inheritDoc} */
    @Override
    public String getStateName() {
        return NAME;
    }

    /** Renews the hold of the same session. */
    @Override
    public void hold(Seat seat, String sessionId, long ttlSeconds) {
        requireHolder(seat, sessionId);
        seat.assignHold(sessionId, seat.now().plusSeconds(ttlSeconds));
    }

    /** Ends the hold and moves the seat to {@link AvailableState}. */
    @Override
    public void release(Seat seat, String sessionId) {
        requireHolder(seat, sessionId);
        seat.clearOwner();
        seat.changeState(new AvailableState(), "released by session " + sessionId);
    }

    /** Books the seat and moves it to {@link BookedState}. */
    @Override
    public void confirmBooking(Seat seat, String sessionId) {
        requireHolder(seat, sessionId);
        seat.assignBooking(sessionId);
        seat.changeState(new BookedState(), "booked by session " + sessionId);
    }

    /** Not allowed: a hold is released, not cancelled. */
    @Override
    public void cancelBooking(Seat seat) {
        throw new IllegalStateException(
                "Seat " + seat.getSeatId() + " is only held; release the hold instead of cancelling");
    }

    private static void requireHolder(Seat seat, String sessionId) {
        if (!sessionId.equals(seat.getHeldBySessionId())) {
            throw new IllegalStateException("Seat " + seat.getSeatId() + " is currently held by another session");
        }
    }
}
