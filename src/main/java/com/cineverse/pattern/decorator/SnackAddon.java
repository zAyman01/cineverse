package com.cineverse.pattern.decorator;

/**
 * Concrete decorator that adds a snack combo to a movie ticket.
 */
// [Pattern: Decorator - ConcreteDecorator] Adds Snack (+40.0 EGP) to a TicketComponent.
public class SnackAddon extends TicketDecorator {

    private static final double ADDITIONAL_PRICE = 40.0;

    /**
     * Wraps a ticket with the snack add-on.
     *
     * @param ticket inner ticket component
     */
    public SnackAddon(TicketComponent ticket) {
        super(ticket);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDescription() {
        return ticket.getDescription() + " + Snack";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double getPrice() {
        return ticket.getPrice() + ADDITIONAL_PRICE;
    }
}
