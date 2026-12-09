package com.cineverse.pattern.decorator;

/**
 * Common component contract for base movie tickets and stackable add-on decorators.
 */
// [Pattern: Decorator - Component] Uniform interface for BaseMovieTicket and TicketDecorator subclasses.
public interface TicketComponent {

    /**
     * Returns the ticket description including all applied add-ons.
     *
     * @return human-readable ticket description
     */
    String getDescription();

    /**
     * Returns the total ticket price including all applied add-ons.
     *
     * @return total price in EGP
     */
    double getPrice();
}
