package com.cineverse.pattern.decorator;

/**
 * Concrete Decorator that adds a premium seat upgrade.
 */
public class PremiumSeatAddon extends TicketDecorator {

    private static final double ADDITIONAL_PRICE = 75.0;

    public PremiumSeatAddon(TicketComponent ticket) {
        super(ticket);
    }

    @Override
    public String getDescription() {
        return ticket.getDescription() + " + Premium Seat";
    }

    @Override
    public double getPrice() {
        return ticket.getPrice() + ADDITIONAL_PRICE;
    }
}
