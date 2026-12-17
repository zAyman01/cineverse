package com.cineverse.pattern.state;

import com.cineverse.model.Seat;

/**
 * The seat is paid for. It can only be cancelled.
 */
// [Pattern: State - ConcreteState] BOOKED: cancel moves the seat to AVAILABLE.
public class BookedState implements SeatState {

    /** Name of this state. */
    public static final String NAME = "BOOKED";

    /** {@inheritDoc} */
    @Override
    public String getStateName() {
        return NAME;
    }

    /** Not allowed: the seat is taken. */
    @Override
    public void hold(Seat seat, String sessionId, long ttlSeconds) {
        throw alreadyBooked(seat);
    }

    /** Not allowed: a booking is cancelled, not released. */
    @Override
    public void release(Seat seat, String sessionId) {
        throw alreadyBooked(seat);
    }

    /** Not allowed: the seat is taken. */
    @Override
    public void confirmBooking(Seat seat, String sessionId) {
        throw alreadyBooked(seat);
    }

    /** Frees the seat and moves it to {@link AvailableState}. */
    @Override
    public void cancelBooking(Seat seat) {
        seat.clearOwner();
        seat.changeState(new AvailableState(), "booking cancelled");
    }

    private static IllegalStateException alreadyBooked(Seat seat) {
        return new IllegalStateException("Seat " + seat.getSeatId() + " is already booked");
    }
}
