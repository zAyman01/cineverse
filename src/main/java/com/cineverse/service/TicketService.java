package com.cineverse.service;

import com.cineverse.pattern.decorator.BaseMovieTicket;
import com.cineverse.pattern.decorator.PopcornAddon;
import com.cineverse.pattern.decorator.PremiumSeatAddon;
import com.cineverse.pattern.decorator.SnackAddon;
import com.cineverse.pattern.decorator.ThreeDAddon;
import com.cineverse.pattern.decorator.TicketComponent;
import com.cineverse.pattern.decorator.VipAddon;

/**
 * Service for creating base movie tickets and applying add-on decorators.
 */
public class TicketService {

    /**
     * Creates a base ticket without add-ons.
     *
     * @param movieName  movie title
     * @param seatNumber seat label
     * @param basePrice  base ticket price
     * @return base ticket component
     */
    public TicketComponent createBaseTicket(String movieName, String seatNumber, double basePrice) {
        return new BaseMovieTicket(movieName, seatNumber, basePrice);
    }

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
