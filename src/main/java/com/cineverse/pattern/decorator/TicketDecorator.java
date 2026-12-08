package com.cineverse.pattern.decorator;

/**
 * Base Decorator in the Decorator Pattern.
 * Wraps another TicketComponent and adds extra behavior.
 */
public abstract class TicketDecorator implements TicketComponent {

    protected final TicketComponent ticket;

    protected TicketDecorator(TicketComponent ticket) {
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket cannot be null");
        }
        this.ticket = ticket;
    }

    @Override
    public String getDescription() {
        return ticket.getDescription();
    }

    @Override
    public double getPrice() {
        return ticket.getPrice();
    }
}
