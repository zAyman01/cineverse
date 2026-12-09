package com.cineverse.service;

import com.cineverse.pattern.builder.Booking;

import java.util.Locale;

/**
 * Formats a {@link Booking} into a human-readable printable ticket summary.
 */
public class PrintableTicket {

    /**
     * Renders a printable text receipt for the given booking.
     *
     * @param booking booking to render, must not be {@code null}
     * @return formatted ticket text
     * @throws IllegalArgumentException if {@code booking} is {@code null}
     */
    public String print(Booking booking) {
        if (booking == null) {
            throw new IllegalArgumentException("Booking cannot be null");
        }

        return "========== CINEVERSE TICKET ==========\n"
                + "Booking ID: " + booking.getBookingId() + "\n"
                + "Customer: " + booking.getCustomerName() + "\n"
                + "Ticket: " + booking.getTicket().getDescription() + "\n"
                + "Payment: " + booking.getPaymentMethod() + "\n"
                + "Status: " + booking.getStatus() + "\n"
                + "Total Price: " + String.format(Locale.ROOT, "%.2f EGP", booking.getTotalPrice()) + "\n"
                + "======================================";
    }
}
