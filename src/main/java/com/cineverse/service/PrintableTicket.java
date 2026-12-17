package com.cineverse.service;

import com.cineverse.pattern.builder.Booking;

import java.util.Locale;

/**
 * Turns a booking into plain text that can be printed.
 */
public final class PrintableTicket {

    private PrintableTicket() {
    }

    /**
     * Writes the ticket text of a booking.
     *
     * @param booking booking to print
     * @return ticket text with several lines
     */
    public static String print(Booking booking) {
        return String.format(Locale.ROOT, """
                        ========== CINEVERSE TICKET ==========
                        Booking ID: %s
                        Customer: %s
                        Ticket: %s
                        Payment: %s
                        Status: %s
                        Total Price: %.2f EGP
                        ======================================""",
                booking.getBookingId(),
                booking.getCustomerName(),
                booking.getTicket().getDescription(),
                booking.getPaymentMethod(),
                booking.getStatus(),
                booking.getTotalPrice());
    }
}
