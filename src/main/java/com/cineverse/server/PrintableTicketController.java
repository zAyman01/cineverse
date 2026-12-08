package com.cineverse.server;

import com.cineverse.pattern.builder.Booking;
import com.cineverse.service.PrintableTicket;

public class PrintableTicketController {

    private final PrintableTicket printableTicket;

    public PrintableTicketController() {
        printableTicket = new PrintableTicket();
    }

    public String printTicket(Booking booking) {
        return printableTicket.print(booking);
    }
}
