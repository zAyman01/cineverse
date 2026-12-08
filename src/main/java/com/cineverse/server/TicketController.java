package com.cineverse.server;

import com.cineverse.pattern.decorator.TicketComponent;
import com.cineverse.service.TicketService;

public class TicketController {

    private final TicketService ticketService;

    public TicketController() {
        ticketService = new TicketService();
    }

    public TicketComponent createTicket(
            String movieName,
            String seatNumber,
            double basePrice) {

        return ticketService.createBaseTicket(
                movieName,
                seatNumber,
                basePrice
        );
    }

    public TicketComponent addPopcorn(TicketComponent ticket) {
        return ticketService.addPopcorn(ticket);
    }

    public TicketComponent addThreeD(TicketComponent ticket) {
        return ticketService.addThreeD(ticket);
    }

    public TicketComponent addVip(TicketComponent ticket) {
        return ticketService.addVip(ticket);
    }

    public TicketComponent addPremiumSeat(TicketComponent ticket) {
        return ticketService.addPremiumSeat(ticket);
    }

    public TicketComponent addSnack(TicketComponent ticket) {
        return ticketService.addSnack(ticket);
    }
}
