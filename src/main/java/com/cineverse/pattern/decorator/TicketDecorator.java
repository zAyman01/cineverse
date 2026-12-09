package com.cineverse.pattern.decorator;

/**
 * Abstract base decorator that delegates to a wrapped {@link TicketComponent}.
 */
// [Pattern: Decorator - Decorator] Abstract wrapper delegating to an inner TicketComponent.
public abstract class TicketDecorator implements TicketComponent {

    protected final TicketComponent ticket;

    /**
     * Wraps an existing ticket component.
     *
     * @param ticket inner ticket component, must not be {@code null}
     * @throws IllegalArgumentException if {@code ticket} is {@code null}
     */
    protected TicketDecorator(TicketComponent ticket) {
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket cannot be null");
        }
        this.ticket = ticket;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDescription() {
        return ticket.getDescription();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double getPrice() {
        return ticket.getPrice();
    }
}
