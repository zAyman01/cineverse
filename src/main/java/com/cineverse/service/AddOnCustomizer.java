package com.cineverse.service;

import com.cineverse.pattern.decorator.PopcornAddon;
import com.cineverse.pattern.decorator.PremiumSeatAddon;
import com.cineverse.pattern.decorator.SnackAddon;
import com.cineverse.pattern.decorator.ThreeDAddon;
import com.cineverse.pattern.decorator.TicketComponent;
import com.cineverse.pattern.decorator.VipAddon;

/**
 * Applies optional add-on decorators to an existing {@link TicketComponent}.
 */
public class AddOnCustomizer {

    /**
     * Applies {@link PopcornAddon} to a ticket.
     *
     * @param ticket inner ticket
     * @return decorated ticket
     */
    public TicketComponent addPopcorn(TicketComponent ticket) {
        return new PopcornAddon(ticket);
    }

    /**
     * Applies {@link ThreeDAddon} to a ticket.
     *
     * @param ticket inner ticket
     * @return decorated ticket
     */
    public TicketComponent addThreeD(TicketComponent ticket) {
        return new ThreeDAddon(ticket);
    }

    /**
     * Applies {@link VipAddon} to a ticket.
     *
     * @param ticket inner ticket
     * @return decorated ticket
     */
    public TicketComponent addVip(TicketComponent ticket) {
        return new VipAddon(ticket);
    }

    /**
     * Applies {@link PremiumSeatAddon} to a ticket.
     *
     * @param ticket inner ticket
     * @return decorated ticket
     */
    public TicketComponent addPremiumSeat(TicketComponent ticket) {
        return new PremiumSeatAddon(ticket);
    }

    /**
     * Applies {@link SnackAddon} to a ticket.
     *
     * @param ticket inner ticket
     * @return decorated ticket
     */
    public TicketComponent addSnack(TicketComponent ticket) {
        return new SnackAddon(ticket);
    }
}
