package com.cineverse.model;

import com.cineverse.pattern.state.AvailableState;
import com.cineverse.pattern.state.HeldState;
import com.cineverse.pattern.state.SeatState;
import com.cineverse.util.PatternTraceLogger;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;

/**
 * Represents a single physical seat in a {@link Showtime}, delegating lifecycle transitions
 * to its current {@link SeatState}.
 */
// [Pattern: State - Context] Delegates hold, release, confirmBooking, and cancelBooking to SeatState.
public class Seat {

    private final String seatId;
    private final String rowLabel;
    private final int seatNumber;
    private final SeatTier tier;
    private final Clock clock;

    private SeatState state;
    private String heldBySessionId;
    private Instant holdExpiresAt;
    private String bookedBySessionId;

    /**
     * Creates an available seat backed by the system UTC clock.
     *
     * @param seatId     seat label (e.g., {@code "C5"}), must not be blank
     * @param rowLabel   row identifier (e.g., {@code "C"}), must not be blank
     * @param seatNumber 1-based column number within the row, must be positive
     * @param tier       seat comfort/pricing tier, must not be {@code null}
     */
    public Seat(String seatId, String rowLabel, int seatNumber, SeatTier tier) {
        this(seatId, rowLabel, seatNumber, tier, Clock.systemUTC());
    }

    /**
     * Creates an available seat backed by an explicit {@link Clock} (useful for deterministic TTL tests).
     *
     * @param seatId     seat label (e.g., {@code "C5"}), must not be blank
     * @param rowLabel   row identifier (e.g., {@code "C"}), must not be blank
     * @param seatNumber 1-based column number within the row, must be positive
     * @param tier       seat comfort/pricing tier, must not be {@code null}
     * @param clock      time source for hold expiration checks, must not be {@code null}
     */
    public Seat(String seatId, String rowLabel, int seatNumber, SeatTier tier, Clock clock) {
        if (seatId == null || seatId.isBlank()) {
            throw new IllegalArgumentException("Seat ID is required");
        }
        if (rowLabel == null || rowLabel.isBlank()) {
            throw new IllegalArgumentException("Row label is required");
        }
        if (seatNumber <= 0) {
            throw new IllegalArgumentException("Seat number must be positive, got: " + seatNumber);
        }
        this.seatId = seatId.trim();
        this.rowLabel = rowLabel.trim();
        this.seatNumber = seatNumber;
        this.tier = Objects.requireNonNull(tier, "Seat tier is required");
        this.clock = Objects.requireNonNull(clock, "Clock is required");
        this.state = new AvailableState();
    }

    /**
     * Places or refreshes a temporary hold on this seat for {@code sessionId}.
     *
     * @param sessionId  owning session identifier
     * @param ttlSeconds hold duration in seconds
     */
    public synchronized void hold(String sessionId, long ttlSeconds) {
        refreshHoldIfExpired();
        state.hold(this, sessionId, ttlSeconds);
    }

    /**
     * Releases an active hold held by {@code sessionId}.
     *
     * @param sessionId owning session identifier
     */
    public synchronized void release(String sessionId) {
        refreshHoldIfExpired();
        state.release(this, sessionId);
    }

    /**
     * Confirms a booking for the seat currently held by {@code sessionId}.
     *
     * @param sessionId owning session identifier
     */
    public synchronized void confirmBooking(String sessionId) {
        refreshHoldIfExpired();
        state.confirmBooking(this, sessionId);
    }

    /**
     * Cancels a confirmed booking and restores the seat to {@link AvailableState}.
     */
    public synchronized void cancelBooking() {
        refreshHoldIfExpired();
        state.cancelBooking(this);
    }

    /**
     * Checks whether an active {@link HeldState} lock has passed its expiration timestamp and,
     * if so, resets the seat back to {@link AvailableState}.
     *
     * @return {@code true} if an expired hold was cleared
     */
    public synchronized boolean refreshHoldIfExpired() {
        if (state instanceof HeldState && isHoldExpired()) {
            clearHold();
            this.state = new AvailableState();
            PatternTraceLogger.getInstance().record(
                    "State",
                    "Seat",
                    "Seat " + seatId + ": HELD -> AVAILABLE (expired hold cleaned up)"
            );
            return true;
        }
        return false;
    }

    /**
     * Returns the current instant from the seat's configured clock.
     *
     * @return current instant
     */
    public Instant now() {
        return clock.instant();
    }

    /**
     * Returns {@code true} when {@link #getHoldExpiresAt()} is set and has been reached or passed.
     *
     * @return {@code true} if the hold is expired
     */
    public synchronized boolean isHoldExpired() {
        return holdExpiresAt != null && !clock.instant().isBefore(holdExpiresAt);
    }

    /**
     * Updates the current {@link SeatState}. Intended for use by {@link SeatState} implementations.
     *
     * @param state new state, must not be {@code null}
     */
    public synchronized void setState(SeatState state) {
        this.state = Objects.requireNonNull(state, "SeatState cannot be null");
    }

    /**
     * Assigns temporary hold ownership and expiry timestamp.
     *
     * @param sessionId owning session identifier
     * @param expiresAt hold expiration instant
     */
    public synchronized void assignHold(String sessionId, Instant expiresAt) {
        this.heldBySessionId = sessionId;
        this.holdExpiresAt = expiresAt;
        this.bookedBySessionId = null;
    }

    /**
     * Marks the seat as permanently booked by {@code sessionId} and clears hold timestamps.
     *
     * @param sessionId booking owner session identifier
     */
    public synchronized void markBooked(String sessionId) {
        this.heldBySessionId = null;
        this.holdExpiresAt = null;
        this.bookedBySessionId = sessionId;
    }

    /**
     * Clears any hold or booking ownership metadata.
     */
    public synchronized void clearHold() {
        this.heldBySessionId = null;
        this.holdExpiresAt = null;
        this.bookedBySessionId = null;
    }

    /**
     * Returns the current {@link SeatState} after expiring any stale hold.
     *
     * @return current seat state
     */
    public synchronized SeatState getState() {
        refreshHoldIfExpired();
        return state;
    }

    /**
     * Returns the current state name (e.g., {@code "AVAILABLE"}, {@code "HELD"}, {@code "BOOKED"}).
     *
     * @return state name
     */
    public synchronized String getStateName() {
        return getState().getStateName();
    }

    /**
     * Returns the seat identifier (e.g., {@code "C5"}).
     *
     * @return seat identifier
     */
    public String getSeatId() {
        return seatId;
    }

    /**
     * Returns the row label (e.g., {@code "C"}).
     *
     * @return row label
     */
    public String getRowLabel() {
        return rowLabel;
    }

    /**
     * Returns the 1-based seat number within its row.
     *
     * @return seat number
     */
    public int getSeatNumber() {
        return seatNumber;
    }

    /**
     * Returns the seat comfort and pricing tier.
     *
     * @return seat tier
     */
    public SeatTier getTier() {
        return tier;
    }

    /**
     * Returns the session ID currently holding this seat, or {@code null} if not held.
     *
     * @return holding session ID or {@code null}
     */
    public synchronized String getHeldBySessionId() {
        refreshHoldIfExpired();
        return heldBySessionId;
    }

    /**
     * Returns the hold expiration instant, or {@code null} if not held.
     *
     * @return expiration timestamp or {@code null}
     */
    public synchronized Instant getHoldExpiresAt() {
        refreshHoldIfExpired();
        return holdExpiresAt;
    }

    /**
     * Returns the session ID that booked this seat, or {@code null} if not booked.
     *
     * @return booking session ID or {@code null}
     */
    public synchronized String getBookedBySessionId() {
        return bookedBySessionId;
    }
}
