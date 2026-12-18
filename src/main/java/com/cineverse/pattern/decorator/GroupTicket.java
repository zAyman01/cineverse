package com.cineverse.pattern.decorator;

import com.cineverse.util.Money;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Several tickets presented as one, because a booking holds a single ticket but may cover several
 * seats.
 *
 * @param tickets one ticket per seat, each with its own add-ons
 */
public record GroupTicket(List<TicketComponent> tickets) implements TicketComponent {

    /** Copies the list, so the group cannot change later. */
    public GroupTicket {
        tickets = List.copyOf(tickets);
    }

    /** Returns the descriptions of all tickets, separated by semicolons. */
    @Override
    public String getDescription() {
        return tickets.stream().map(TicketComponent::getDescription).collect(Collectors.joining("; "));
    }

    /** Returns the sum of all ticket prices, rounded to two decimal places. */
    @Override
    public double getPrice() {
        return Money.round(tickets.stream().mapToDouble(TicketComponent::getPrice).sum());
    }
}
