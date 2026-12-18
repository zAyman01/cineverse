package com.cineverse.model;

import com.cineverse.pattern.state.HeldState;

import java.time.Instant;

/**
 * Read-only copy of a {@link Seat} at one moment. This is the seat object the web page receives.
 *
 * @param seatId          seat label, for example {@code "C5"}
 * @param row             row letter, for example {@code "C"}
 * @param column          position within the row, starting at 1
 * @param tier            comfort and pricing tier
 * @param state           {@code AVAILABLE}, {@code HELD} or {@code BOOKED}
 * @param heldBySessionId session holding the seat, or {@code null} when it is not held
 * @param holdExpiresAt   end of the hold, or {@code null} when the seat is not held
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
     * Copies the current state of a seat.
     *
     * @param seat seat to copy
     * @return the copy
     */
    public static SeatView of(Seat seat) {
        // The seat locks itself for every change, so this lock keeps the values consistent.
        synchronized (seat) {
            String holder = seat.getHeldBySessionId();
            Instant expiresAt = seat.getHoldExpiresAt();
            // Read last: if the hold ended just now, the state is no longer HELD and the owner is dropped.
            String state = seat.getStateName();
            boolean held = HeldState.NAME.equals(state);
            return new SeatView(seat.getSeatId(), seat.getRowLabel(), seat.getSeatNumber(), seat.getTier(),
                    state, held ? holder : null, held ? expiresAt : null);
        }
    }
}
