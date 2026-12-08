package com.cineverse.pattern.decorator;

/**
 * Concrete Decorator that adds popcorn to a movie ticket.
 */
public class PopcornAddon extends TicketDecorator {

    private static final double ADDITIONAL_PRICE = 50.0;

    public PopcornAddon(TicketComponent ticket) {
        super(ticket);
    }

    @Override
    public String getDescription() {
        return ticket.getDescription() + " + Popcorn";
    }

    @Override
    public double getPrice() {
        return ticket.getPrice() + ADDITIONAL_PRICE;
    }
}
