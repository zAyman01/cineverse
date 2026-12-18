package com.cineverse.api;

import com.cineverse.pattern.builder.Booking;
import com.cineverse.util.Money;

/**
 * JSON form of a {@link Booking}.
 *
 * @param bookingId         booking identifier
 * @param customerName      name of the customer
 * @param ticketDescription movie, seats and add-ons
 * @param totalPrice        total price in EGP
 * @param paymentMethod     name of the payment method
 * @param status            {@code PENDING}, {@code CONFIRMED} or {@code CANCELLED}
 * @param paid              whether the booking was paid at checkout and can no longer be changed
 */
record BookingResponse(
        String bookingId,
        String customerName,
        String ticketDescription,
        double totalPrice,
        String paymentMethod,
        String status,
        boolean paid) {

    static BookingResponse of(Booking booking, boolean paid) {
        return new BookingResponse(
                booking.getBookingId(),
                booking.getCustomerName(),
                booking.getTicket().getDescription(),
                Money.round(booking.getTotalPrice()),
                booking.getPaymentMethod(),
                booking.getStatus().name(),
                paid);
    }
}
