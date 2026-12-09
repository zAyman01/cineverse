package com.cineverse.server;

import com.cineverse.pattern.builder.Booking;
import com.cineverse.service.PrintableTicket;

/**
 * Controller delegating printable ticket receipt formatting.
 */
public class PrintableTicketController {

    private final PrintableTicket printableTicket;

    /**
     * Creates a controller with a default {@link PrintableTicket} formatter.
     */
    public PrintableTicketController() {
        this.printableTicket = new PrintableTicket();
    }

    /**
     * Formats the given booking into a printable ticket receipt.
     *
     * @param booking booking to format
     * @return formatted ticket text
     */
    public String printTicket(Booking booking) {
        return printableTicket.print(booking);
    }
}
