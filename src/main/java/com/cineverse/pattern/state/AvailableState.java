package com.cineverse.pattern.state;

import com.cineverse.model.Seat;
import com.cineverse.util.PatternTraceLogger;

import java.time.Instant;

/**
 * Concrete state representing an unreserved {@link Seat} ready to be held.
 */
// [Pattern: State - ConcreteState] Allows holding an available seat and rejects invalid transitions.
public class AvailableState implements SeatState {

    /**
     * {@inheritDoc}
     */
    @Override
    public String getStateName() {
        return "AVAILABLE";
    }

    /**
     * Places a timed hold on the seat and transitions it to {@link HeldState}.
     *
     * @param seat       target seat
     * @param sessionId  owning session identifier, must not be blank
     * @param ttlSeconds hold duration in seconds, must be positive
     * @throws IllegalArgumentException if {@code sessionId} is blank or {@code ttlSeconds <= 0}
     */
    @Override
    public void hold(Seat seat, String sessionId, long ttlSeconds) {
        if (sessionId == null || sessionId.isBlank()) {
            throw new IllegalArgumentException("Session ID is required to hold a seat");
        }
        if (ttlSeconds <= 0) {
            throw new IllegalArgumentException("Hold TTL must be positive, got: " + ttlSeconds);
        }
        String normalizedSession = sessionId.trim();
        Instant expiresAt = seat.now().plusSeconds(ttlSeconds);
        seat.assignHold(normalizedSession, expiresAt);
        seat.setState(new HeldState());
        PatternTraceLogger.getInstance().record(
                "State",
                "AvailableState",
                "Seat " + seat.getSeatId() + ": AVAILABLE -> HELD (session=" + normalizedSession + ", ttl=" + ttlSeconds + "s)"
        );
    }

    /**
     * Rejects releasing a seat that is already available.
     */
    @Override
    public void release(Seat seat, String sessionId) {
        throw new IllegalStateException("Seat " + seat.getSeatId() + " is already available");
    }

    /**
     * Rejects confirming a booking without an active hold.
     */
    @Override
    public void confirmBooking(Seat seat, String sessionId) {
        throw new IllegalStateException("Seat " + seat.getSeatId() + " must be held before booking");
    }

    /**
     * Rejects cancelling a seat that is not booked.
     */
    @Override
    public void cancelBooking(Seat seat) {
        throw new IllegalStateException("Seat " + seat.getSeatId() + " is not booked");
    }
}
