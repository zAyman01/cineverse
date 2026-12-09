package com.cineverse.pattern.decorator;

/**
 * Concrete decorator that adds 3D glasses and screening upgrade to a movie ticket.
 */
// [Pattern: Decorator - ConcreteDecorator] Adds 3D viewing (+30.0 EGP) to a TicketComponent.
public class ThreeDAddon extends TicketDecorator {

    private static final double ADDITIONAL_PRICE = 30.0;

    /**
     * Wraps a ticket with the 3D add-on.
     *
     * @param ticket inner ticket component
     */
    public ThreeDAddon(TicketComponent ticket) {
        super(ticket);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDescription() {
        return ticket.getDescription() + " + 3D";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double getPrice() {
        return ticket.getPrice() + ADDITIONAL_PRICE;
    }
}
