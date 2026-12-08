package com.cineverse.pattern.decorator;

/**
 * Concrete Decorator that adds 3D viewing to a movie ticket.
 */
public class ThreeDAddon extends TicketDecorator {

    private static final double ADDITIONAL_PRICE = 30.0;

    public ThreeDAddon(TicketComponent ticket) {
        super(ticket);
    }

    @Override
    public String getDescription() {
        return ticket.getDescription() + " + 3D";
    }

    @Override
    public double getPrice() {
        return ticket.getPrice() + ADDITIONAL_PRICE;
    }
}
