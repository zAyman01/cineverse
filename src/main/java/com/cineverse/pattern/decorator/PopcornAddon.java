package com.cineverse.pattern.decorator;

/**
 * Concrete decorator that adds a popcorn combo to a movie ticket.
 */
// [Pattern: Decorator - ConcreteDecorator] Adds Popcorn (+50.0 EGP) to a TicketComponent.
public class PopcornAddon extends TicketDecorator {

    private static final double ADDITIONAL_PRICE = 50.0;

    /**
     * Wraps a ticket with the popcorn add-on.
     *
     * @param ticket inner ticket component
     */
    public PopcornAddon(TicketComponent ticket) {
        super(ticket);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDescription() {
        return ticket.getDescription() + " + Popcorn";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double getPrice() {
        return ticket.getPrice() + ADDITIONAL_PRICE;
    }
}
