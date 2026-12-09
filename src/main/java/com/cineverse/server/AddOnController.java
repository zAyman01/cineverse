package com.cineverse.server;

import com.cineverse.pattern.decorator.TicketComponent;
import com.cineverse.service.AddOnCustomizer;

/**
 * Controller exposing ticket add-on customization helpers.
 */
public class AddOnController {

    private final AddOnCustomizer customizer;

    /**
     * Creates a controller backed by a default {@link AddOnCustomizer}.
     */
    public AddOnController() {
        this.customizer = new AddOnCustomizer();
    }

    /**
     * Adds popcorn to a ticket.
     *
     * @param ticket inner ticket
     * @return decorated ticket
     */
    public TicketComponent addPopcorn(TicketComponent ticket) {
        return customizer.addPopcorn(ticket);
    }

    /**
     * Adds 3D viewing to a ticket.
     *
     * @param ticket inner ticket
     * @return decorated ticket
     */
    public TicketComponent addThreeD(TicketComponent ticket) {
        return customizer.addThreeD(ticket);
    }

    /**
     * Adds VIP upgrade to a ticket.
     *
     * @param ticket inner ticket
     * @return decorated ticket
     */
    public TicketComponent addVip(TicketComponent ticket) {
        return customizer.addVip(ticket);
    }

    /**
     * Adds premium seat upgrade to a ticket.
     *
     * @param ticket inner ticket
     * @return decorated ticket
     */
    public TicketComponent addPremiumSeat(TicketComponent ticket) {
        return customizer.addPremiumSeat(ticket);
    }

    /**
     * Adds a snack to a ticket.
     *
     * @param ticket inner ticket
     * @return decorated ticket
     */
    public TicketComponent addSnack(TicketComponent ticket) {
        return customizer.addSnack(ticket);
    }
}
