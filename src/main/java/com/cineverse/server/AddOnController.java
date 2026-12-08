package com.cineverse.server;

import com.cineverse.pattern.decorator.TicketComponent;
import com.cineverse.service.AddOnCustomizer;

public class AddOnController {

    private final AddOnCustomizer customizer;

    public AddOnController() {
        customizer = new AddOnCustomizer();
    }

    public TicketComponent addPopcorn(TicketComponent ticket) {
        return customizer.addPopcorn(ticket);
    }

    public TicketComponent addThreeD(TicketComponent ticket) {
        return customizer.addThreeD(ticket);
    }

    public TicketComponent addVip(TicketComponent ticket) {
        return customizer.addVip(ticket);
    }

    public TicketComponent addPremiumSeat(TicketComponent ticket) {
        return customizer.addPremiumSeat(ticket);
    }

    public TicketComponent addSnack(TicketComponent ticket) {
        return customizer.addSnack(ticket);
    }
}
