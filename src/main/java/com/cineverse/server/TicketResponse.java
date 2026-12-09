package com.cineverse.server;

import com.cineverse.pattern.decorator.TicketComponent;

/**
 * JSON-friendly DTO representing a decorated {@link TicketComponent}.
 */
public class TicketResponse {

    private final String description;
    private final double price;

    /**
     * Creates a response DTO from a {@link TicketComponent}.
     *
     * @param ticket ticket component, must not be {@code null}
     * @throws IllegalArgumentException if {@code ticket} is {@code null}
     */
    public TicketResponse(TicketComponent ticket) {
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket cannot be null");
        }
        this.description = ticket.getDescription();
        this.price = ticket.getPrice();
    }

    /**
     * Returns the full ticket description.
     *
     * @return description string
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the total ticket price.
     *
     * @return price in EGP
     */
    public double getPrice() {
        return price;
    }
}
