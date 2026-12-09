package com.cineverse.pattern.state;

import com.cineverse.model.Seat;
import com.cineverse.util.PatternTraceLogger;

import java.time.Instant;

/**
 * Concrete state representing a {@link Seat} temporarily locked to a user session until timeout or confirmation.
 */
// [Pattern: State - ConcreteState] Enforces session ownership and hold TTL expiration before confirmation/release.
public class HeldState implements SeatState {

    /**
     * {@inheritDoc}
     */
    @Override
    public String getStateName() {
        return "HELD";
    }

    /**
     * Refreshes the hold TTL for the owning session, or re-holds if the prior hold expired.
     *
     * @throws IllegalArgumentException if {@code sessionId} is blank or {@code ttlSeconds <= 0}
     * @throws IllegalStateException    if another session holds an active lock on this seat
     */
    @Override
    public void hold(Seat seat, String sessionId, long ttlSeconds) {
        if (sessionId == null || sessionId.isBlank()) {
            throw new IllegalArgumentException("Session ID is required to hold a seat");
        }
        if (ttlSeconds <= 0) {
            throw new IllegalArgumentException("Hold TTL must be positive, got: " + ttlSeconds);
        }
        if (revertIfExpired(seat)) {
            seat.getState().hold(seat, sessionId, ttlSeconds);
            return;
        }
        String normalizedSession = sessionId.trim();
        if (!normalizedSession.equals(seat.getHeldBySessionId())) {
            throw new IllegalStateException(
                    "Seat " + seat.getSeatId() + " is currently held by another session");
        }
        Instant refreshedExpiry = seat.now().plusSeconds(ttlSeconds);
        seat.assignHold(normalizedSession, refreshedExpiry);
        PatternTraceLogger.getInstance().record(
                "State",
                "HeldState",
                "Seat " + seat.getSeatId() + ": HELD refreshed (session=" + normalizedSession + ", ttl=" + ttlSeconds + "s)"
        );
    }

    /**
     * Releases the seat back to {@link AvailableState} when requested by the owning session or after expiry.
     *
     * @throws IllegalArgumentException if {@code sessionId} is blank and the hold is still active
     * @throws IllegalStateException    if another session owns the active hold
     */
    @Override
    public void release(Seat seat, String sessionId) {
        if (revertIfExpired(seat)) {
            return;
        }
        if (sessionId == null || sessionId.isBlank()) {
            throw new IllegalArgumentException("Session ID is required to release a seat");
        }
        String normalizedSession = sessionId.trim();
        if (!normalizedSession.equals(seat.getHeldBySessionId())) {
            throw new IllegalStateException(
                    "Seat " + seat.getSeatId() + " is held by another session and cannot be released");
        }
        seat.clearHold();
        seat.setState(new AvailableState());
        PatternTraceLogger.getInstance().record(
                "State",
                "HeldState",
                "Seat " + seat.getSeatId() + ": HELD -> AVAILABLE (released by " + normalizedSession + ")"
        );
    }

    /**
     * Confirms the booking for the owning session and transitions the seat to {@link BookedState}.
     *
     * @throws IllegalArgumentException if {@code sessionId} is blank
     * @throws IllegalStateException    if the hold expired or belongs to another session
     */
    @Override
    public void confirmBooking(Seat seat, String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            throw new IllegalArgumentException("Session ID is required to confirm a seat booking");
        }
        if (revertIfExpired(seat)) {
            throw new IllegalStateException("Hold expired for seat " + seat.getSeatId());
        }
        String normalizedSession = sessionId.trim();
        if (!normalizedSession.equals(seat.getHeldBySessionId())) {
            throw new IllegalStateException(
                    "Seat " + seat.getSeatId() + " is held by another session and cannot be booked");
        }
        seat.markBooked(normalizedSession);
        seat.setState(new BookedState());
        PatternTraceLogger.getInstance().record(
                "State",
                "HeldState",
                "Seat " + seat.getSeatId() + ": HELD -> BOOKED (session=" + normalizedSession + ")"
        );
    }

    /**
     * Rejects cancelling a booking while the seat is still only held.
     */
    @Override
    public void cancelBooking(Seat seat) {
        throw new IllegalStateException(
                "Seat " + seat.getSeatId() + " is only held; release the hold instead of cancelling");
    }

    private boolean revertIfExpired(Seat seat) {
        if (!seat.isHoldExpired()) {
            return false;
        }
        seat.clearHold();
        seat.setState(new AvailableState());
        PatternTraceLogger.getInstance().record(
                "State",
                "HeldState",
                "Seat " + seat.getSeatId() + ": HELD -> AVAILABLE (hold expired)"
        );
        return true;
    }
}
