package com.cineverse.pattern.decorator;

/**
 * Concrete Decorator that adds a snack to a movie ticket.
 */
public class SnackAddon extends TicketDecorator {

    private static final double ADDITIONAL_PRICE = 40.0;

    public SnackAddon(TicketComponent ticket) {
        super(ticket);
    }

    @Override
    public String getDescription() {
        return ticket.getDescription() + " + Snack";
    }

    @Override
    public double getPrice() {
        return ticket.getPrice() + ADDITIONAL_PRICE;
    }
}
