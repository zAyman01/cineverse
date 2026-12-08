package com.cineverse.pattern.decorator;

/**
 * Component interface for movie tickets.
 *
 * Decorator Pattern:
 * Both the base ticket and ticket add-ons implement this interface.
 */
public interface TicketComponent {

    /**
     * Returns the ticket description including all applied add-ons.
     */
    String getDescription();

    /**
     * Returns the total ticket price including all applied add-ons.
     */
    double getPrice();
}
