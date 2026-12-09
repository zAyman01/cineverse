package com.cineverse.pattern.decorator;

/**
 * Concrete decorator that upgrades a movie ticket to VIP lounge access.
 */
// [Pattern: Decorator - ConcreteDecorator] Adds VIP upgrade (+100.0 EGP) to a TicketComponent.
public class VipAddon extends TicketDecorator {

    private static final double ADDITIONAL_PRICE = 100.0;

    /**
     * Wraps a ticket with the VIP upgrade.
     *
     * @param ticket inner ticket component
     */
    public VipAddon(TicketComponent ticket) {
        super(ticket);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDescription() {
        return ticket.getDescription() + " + VIP";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double getPrice() {
        return ticket.getPrice() + ADDITIONAL_PRICE;
    }
}
