package com.cineverse.service;

import com.cineverse.pattern.decorator.BaseMovieTicket;
import com.cineverse.pattern.decorator.PremiumSeatAddon;
import com.cineverse.pattern.decorator.PopcornAddon;
import com.cineverse.pattern.decorator.SnackAddon;
import com.cineverse.pattern.decorator.ThreeDAddon;
import com.cineverse.pattern.decorator.TicketComponent;
import com.cineverse.pattern.decorator.VipAddon;

public class TicketService {

    public TicketComponent createBaseTicket(
            String movieName,
            String seatNumber,
            double basePrice) {

        return new BaseMovieTicket(
                movieName,
                seatNumber,
                basePrice
        );
    }

    public TicketComponent addPopcorn(TicketComponent ticket) {
        return new PopcornAddon(ticket);
    }

    public TicketComponent addThreeD(TicketComponent ticket) {
        return new ThreeDAddon(ticket);
    }

    public TicketComponent addVip(TicketComponent ticket) {
        return new VipAddon(ticket);
    }

    public TicketComponent addPremiumSeat(TicketComponent ticket) {
        return new PremiumSeatAddon(ticket);
    }

    public TicketComponent addSnack(TicketComponent ticket) {
        return new SnackAddon(ticket);
    }
}
