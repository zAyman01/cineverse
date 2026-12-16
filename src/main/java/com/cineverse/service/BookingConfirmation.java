package com.cineverse.service;

import com.cineverse.model.PaymentReceipt;
import com.cineverse.pattern.builder.Booking;

import java.util.List;

/**
 * A paid {@link Booking} together with the seats and payment it belongs to.
 *
 * @param booking    booking assembled by {@code BookingBuilder}; its ticket covers every seat
 * @param showtimeId showtime the seats belong to
 * @param sessionId  session that made the booking
 * @param seatIds    booked seat labels
 * @param receipt    receipt returned by the payment strategy
 */
public record BookingConfirmation(
        Booking booking,
        String showtimeId,
        String sessionId,
        List<String> seatIds,
        PaymentReceipt receipt) {

    /**
     * Copies the seat labels so the confirmation cannot change after it is created.
     */
    public BookingConfirmation {
        seatIds = List.copyOf(seatIds);
    }
}
