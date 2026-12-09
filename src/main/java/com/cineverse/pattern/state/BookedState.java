package com.cineverse.pattern.state;

import com.cineverse.model.Seat;
import com.cineverse.util.PatternTraceLogger;

/**
 * Concrete state representing a permanently booked {@link Seat}.
 */
// [Pattern: State - ConcreteState] Rejects holds/releases/re-bookings and restores availability on cancellation.
public class BookedState implements SeatState {

    /**
     * {@inheritDoc}
     */
    @Override
    public String getStateName() {
        return "BOOKED";
    }

    /**
     * Rejects holding a seat that is already booked.
     */
    @Override
    public void hold(Seat seat, String sessionId, long ttlSeconds) {
        throw new IllegalStateException("Seat " + seat.getSeatId() + " is already booked");
    }

    /**
     * Rejects releasing a booked seat via hold release.
     */
    @Override
    public void release(Seat seat, String sessionId) {
        throw new IllegalStateException("Seat " + seat.getSeatId() + " is already booked; cancel the booking instead");
    }

    /**
     * Rejects confirming a seat that is already booked.
     */
    @Override
    public void confirmBooking(Seat seat, String sessionId) {
        throw new IllegalStateException("Seat " + seat.getSeatId() + " is already booked");
    }

    /**
     * Cancels the booking, clears ownership metadata, and restores the seat to {@link AvailableState}.
     */
    @Override
    public void cancelBooking(Seat seat) {
        seat.clearHold();
        seat.setState(new AvailableState());
        PatternTraceLogger.getInstance().record(
                "State",
                "BookedState",
                "Seat " + seat.getSeatId() + ": BOOKED -> AVAILABLE (booking cancelled)"
        );
    }
}
