package com.cineverse.service;

import com.cineverse.model.PaymentReceipt;
import com.cineverse.pattern.builder.Booking;

import java.util.List;

/**
 * A booking paid at checkout, with the seats and payment that belong to it.
 *
 * @param booking    the booking; its ticket covers every seat
 * @param showtimeId showtime the seats belong to
 * @param sessionId  session that made the booking
 * @param seatIds    booked seat labels
 * @param receipt    proof of payment
 */
public record BookingConfirmation(
        Booking booking,
        String showtimeId,
        String sessionId,
        List<String> seatIds,
        PaymentReceipt receipt) {

    /** Copies the seat labels, so the confirmation cannot change later. */
    public BookingConfirmation {
        seatIds = List.copyOf(seatIds);
    }

    /**
     * Cancels the booking and keeps the seats and receipt for the history.
     *
     * @return the confirmation with a cancelled booking
     * @throws IllegalStateException if the booking is already cancelled
     */
    public BookingConfirmation cancel() {
        return new BookingConfirmation(booking.cancel(), showtimeId, sessionId, seatIds, receipt);
    }
}
