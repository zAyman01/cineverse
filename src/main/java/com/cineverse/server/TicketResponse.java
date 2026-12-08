package com.cineverse.server;

import com.cineverse.pattern.decorator.TicketComponent;

public class TicketResponse {

    private final String description;
    private final double price;

    public TicketResponse(TicketComponent ticket) {
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket cannot be null");
        }

        this.description = ticket.getDescription();
        this.price = ticket.getPrice();
    }

    public String getDescription() {
        return description;
    }

    public double getPrice() {
        return price;
    }
}
