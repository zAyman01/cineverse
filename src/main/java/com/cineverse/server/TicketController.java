package com.cineverse.server;

import com.cineverse.pattern.decorator.TicketComponent;
import com.cineverse.service.TicketService;

/**
 * Controller exposing ticket creation and add-on wrapping operations.
 */
public class TicketController {

    private final TicketService ticketService;

    /**
     * Creates a controller backed by a default {@link TicketService}.
     */
    public TicketController() {
        this.ticketService = new TicketService();
    }

    /**
     * Creates a base ticket without add-ons.
     *
     * @param movieName  movie title
     * @param seatNumber seat label
     * @param basePrice  base ticket price
     * @return base ticket component
     */
    public TicketComponent createTicket(String movieName, String seatNumber, double basePrice) {
        return ticketService.createBaseTicket(movieName, seatNumber, basePrice);
    }

    /**
     * Adds popcorn to a ticket.
     *
     * @param ticket inner ticket
     * @return decorated ticket
     */
    public TicketComponent addPopcorn(TicketComponent ticket) {
        return ticketService.addPopcorn(ticket);
    }

    /**
     * Adds 3D viewing to a ticket.
     *
     * @param ticket inner ticket
     * @return decorated ticket
     */
    public TicketComponent addThreeD(TicketComponent ticket) {
        return ticketService.addThreeD(ticket);
    }

    /**
     * Adds VIP upgrade to a ticket.
     *
     * @param ticket inner ticket
     * @return decorated ticket
     */
    public TicketComponent addVip(TicketComponent ticket) {
        return ticketService.addVip(ticket);
    }

    /**
     * Adds premium seat upgrade to a ticket.
     *
     * @param ticket inner ticket
     * @return decorated ticket
     */
    public TicketComponent addPremiumSeat(TicketComponent ticket) {
        return ticketService.addPremiumSeat(ticket);
    }

    /**
     * Adds a snack to a ticket.
     *
     * @param ticket inner ticket
     * @return decorated ticket
     */
    public TicketComponent addSnack(TicketComponent ticket) {
        return ticketService.addSnack(ticket);
    }
}
