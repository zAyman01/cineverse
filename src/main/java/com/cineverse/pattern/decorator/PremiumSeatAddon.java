package com.cineverse.pattern.decorator;

/**
 * Concrete decorator that adds a premium recliner seat upgrade to a movie ticket.
 */
// [Pattern: Decorator - ConcreteDecorator] Adds Premium Seat (+75.0 EGP) to a TicketComponent.
public class PremiumSeatAddon extends TicketDecorator {

    private static final double ADDITIONAL_PRICE = 75.0;

    /**
     * Wraps a ticket with the premium seat upgrade.
     *
     * @param ticket inner ticket component
     */
    public PremiumSeatAddon(TicketComponent ticket) {
        super(ticket);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDescription() {
        return ticket.getDescription() + " + Premium Seat";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double getPrice() {
        return ticket.getPrice() + ADDITIONAL_PRICE;
    }
}
