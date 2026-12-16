package com.cineverse.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Immutable snapshot of one {@link Seat}, safe to hand to callers and to serialize as JSON.
 *
 * @param seatId          seat label, for example {@code "C5"}
 * @param row             row label, for example {@code "C"}
 * @param column          1-based seat number within the row
 * @param tier            seat comfort and pricing tier
 * @param state           state name: {@code AVAILABLE}, {@code HELD} or {@code BOOKED}
 * @param heldBySessionId session holding the seat, or {@code null} when it is not held
 * @param holdExpiresAt   instant the hold ends, or {@code null} when the seat is not held
 */
public record SeatView(
        String seatId,
        String row,
        int column,
        SeatTier tier,
        String state,
        String heldBySessionId,
        Instant holdExpiresAt) {

    /**
     * Captures the current state of a seat.
     *
     * @param seat seat to capture, must not be {@code null}
     * @return consistent snapshot of the seat
     */
    public static SeatView of(Seat seat) {
        Objects.requireNonNull(seat, "Seat is required");
        // Seat guards its own fields with its monitor, so holding it keeps these reads consistent.
        synchronized (seat) {
            // Read the owner and expiry first: if the hold lapses in between, the state check drops them.
            String holder = seat.getHeldBySessionId();
            Instant expiresAt = seat.getHoldExpiresAt();
            String state = seat.getStateName();
            boolean held = "HELD".equals(state);
            return new SeatView(seat.getSeatId(), seat.getRowLabel(), seat.getSeatNumber(), seat.getTier(),
                    state, held ? holder : null, held ? expiresAt : null);
        }
    }
}
