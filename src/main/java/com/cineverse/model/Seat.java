package com.cineverse.model;

import com.cineverse.pattern.state.AvailableState;
import com.cineverse.pattern.state.HeldState;
import com.cineverse.pattern.state.SeatState;
import com.cineverse.util.PatternTraceLogger;
import com.cineverse.util.Validate;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;

/**
 * One seat of a {@link Showtime}. What may happen to a seat depends on its current
 * {@link SeatState}, so every action is passed on to the state object.
 *
 * <p>A hold that ran out is cleared the next time the seat is used, so no background timer is needed.
 */
// [Pattern: State - Context] Passes hold, release, confirm and cancel on to its current SeatState.
public class Seat {

    private final String seatId;
    private final String rowLabel;
    private final int seatNumber;
    private final SeatTier tier;
    private final Clock clock;

    private SeatState state = new AvailableState();
    private String heldBySessionId;
    private Instant holdExpiresAt;
    private String bookedBySessionId;

    /**
     * Creates an available seat that uses the system clock.
     *
     * @param seatId     seat label, for example {@code "C5"}
     * @param rowLabel   row letter, for example {@code "C"}
     * @param seatNumber position within the row, starting at 1
     * @param tier       comfort and pricing tier
     */
    public Seat(String seatId, String rowLabel, int seatNumber, SeatTier tier) {
        this(seatId, rowLabel, seatNumber, tier, Clock.systemUTC());
    }

    /**
     * Creates an available seat with its own clock, so tests can control when a hold expires.
     *
     * @param seatId     seat label, for example {@code "C5"}
     * @param rowLabel   row letter, for example {@code "C"}
     * @param seatNumber position within the row, starting at 1
     * @param tier       comfort and pricing tier
     * @param clock      time source for hold expiry
     */
    public Seat(String seatId, String rowLabel, int seatNumber, SeatTier tier, Clock clock) {
        if (seatNumber <= 0) {
            throw new IllegalArgumentException("Seat number must be positive, got: " + seatNumber);
        }
        this.seatId = Validate.requireText(seatId, "Seat ID");
        this.rowLabel = Validate.requireText(rowLabel, "Row label");
        this.seatNumber = seatNumber;
        this.tier = Objects.requireNonNull(tier, "Seat tier is required");
        this.clock = Objects.requireNonNull(clock, "Clock is required");
    }

    // ---------- Actions, decided by the current state ----------

    /**
     * Reserves the seat for a session for a limited time, or renews its existing hold.
     *
     * @param sessionId  session that wants the seat
     * @param ttlSeconds how long the hold lasts, in seconds
     * @throws IllegalArgumentException if the session is blank or the duration is not positive
     * @throws IllegalStateException    if the seat is booked or held by another session
     */
    public synchronized void hold(String sessionId, long ttlSeconds) {
        String session = Validate.requireText(sessionId, "Session ID");
        if (ttlSeconds <= 0) {
            throw new IllegalArgumentException("Hold duration must be positive, got: " + ttlSeconds);
        }
        clearExpiredHold();
        state.hold(this, session, ttlSeconds);
    }

    /**
     * Gives up a hold, so the seat is available again.
     *
     * @param sessionId session that holds the seat
     * @throws IllegalArgumentException if the session is blank
     * @throws IllegalStateException    if the session does not hold the seat
     */
    public synchronized void release(String sessionId) {
        String session = Validate.requireText(sessionId, "Session ID");
        clearExpiredHold();
        state.release(this, session);
    }

    /**
     * Turns a hold into a booking.
     *
     * @param sessionId session that holds the seat
     * @throws IllegalArgumentException if the session is blank
     * @throws IllegalStateException    if the session does not hold the seat
     */
    public synchronized void confirmBooking(String sessionId) {
        String session = Validate.requireText(sessionId, "Session ID");
        clearExpiredHold();
        state.confirmBooking(this, session);
    }

    /**
     * Cancels a booking, so the seat is available again.
     *
     * @throws IllegalStateException if the seat is not booked
     */
    public synchronized void cancelBooking() {
        clearExpiredHold();
        state.cancelBooking(this);
    }

    // ---------- Changes made by the state objects ----------

    /**
     * Moves the seat to another state and records the change in the pattern trace. Only
     * {@link SeatState} classes call this.
     *
     * @param newState state to move to
     * @param reason   why the state changed, shown in the trace
     */
    public synchronized void changeState(SeatState newState, String reason) {
        SeatState oldState = state;
        state = Objects.requireNonNull(newState, "Seat state is required");
        PatternTraceLogger.getInstance().record("State", oldState.getClass().getSimpleName(),
                "Seat " + seatId + ": " + oldState.getStateName() + " -> " + newState.getStateName()
                        + " (" + reason + ")");
    }

    /**
     * Stores which session holds the seat and until when.
     *
     * @param sessionId session that holds the seat
     * @param expiresAt time the hold ends
     */
    public synchronized void assignHold(String sessionId, Instant expiresAt) {
        heldBySessionId = sessionId;
        holdExpiresAt = expiresAt;
        bookedBySessionId = null;
    }

    /**
     * Stores which session booked the seat.
     *
     * @param sessionId session that booked the seat
     */
    public synchronized void assignBooking(String sessionId) {
        heldBySessionId = null;
        holdExpiresAt = null;
        bookedBySessionId = sessionId;
    }

    /** Forgets who held or booked the seat. */
    public synchronized void clearOwner() {
        heldBySessionId = null;
        holdExpiresAt = null;
        bookedBySessionId = null;
    }

    /**
     * Returns the current time of the seat's clock.
     *
     * @return current time
     */
    public Instant now() {
        return clock.instant();
    }

    private void clearExpiredHold() {
        if (state instanceof HeldState && !now().isBefore(holdExpiresAt)) {
            clearOwner();
            changeState(new AvailableState(), "hold expired");
        }
    }

    // ---------- Information ----------

    /**
     * Returns the name of the current state.
     *
     * @return {@code "AVAILABLE"}, {@code "HELD"} or {@code "BOOKED"}
     */
    public synchronized String getStateName() {
        clearExpiredHold();
        return state.getStateName();
    }

    /**
     * Returns whether the seat can be held right now.
     *
     * @return {@code true} if nobody holds or booked the seat
     */
    public boolean isAvailable() {
        return AvailableState.NAME.equals(getStateName());
    }

    /**
     * Returns the session holding the seat.
     *
     * @return session identifier, or {@code null} if the seat is not held
     */
    public synchronized String getHeldBySessionId() {
        clearExpiredHold();
        return heldBySessionId;
    }

    /**
     * Returns when the hold ends.
     *
     * @return end of the hold, or {@code null} if the seat is not held
     */
    public synchronized Instant getHoldExpiresAt() {
        clearExpiredHold();
        return holdExpiresAt;
    }

    /**
     * Returns the session that booked the seat.
     *
     * @return session identifier, or {@code null} if the seat is not booked
     */
    public synchronized String getBookedBySessionId() {
        return bookedBySessionId;
    }

    /**
     * Returns the seat label.
     *
     * @return label such as {@code "C5"}
     */
    public String getSeatId() {
        return seatId;
    }

    /**
     * Returns the row letter.
     *
     * @return letter such as {@code "C"}
     */
    public String getRowLabel() {
        return rowLabel;
    }

    /**
     * Returns the position within the row.
     *
     * @return seat number, starting at 1
     */
    public int getSeatNumber() {
        return seatNumber;
    }

    /**
     * Returns the comfort and pricing tier.
     *
     * @return seat tier
     */
    public SeatTier getTier() {
        return tier;
    }
}
