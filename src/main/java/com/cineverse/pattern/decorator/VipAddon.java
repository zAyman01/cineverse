package com.cineverse.pattern.decorator;

/**
 * Concrete Decorator that upgrades a movie ticket to VIP.
 */
public class VipAddon extends TicketDecorator {

    private static final double ADDITIONAL_PRICE = 100.0;

    public VipAddon(TicketComponent ticket) {
        super(ticket);
    }

    @Override
    public String getDescription() {
        return ticket.getDescription() + " + VIP";
    }

    @Override
    public double getPrice() {
        return ticket.getPrice() + ADDITIONAL_PRICE;
    }
}
