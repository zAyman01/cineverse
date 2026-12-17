package com.cineverse.service;

import com.cineverse.model.SeatTier;

import java.util.List;

/**
 * Itemized price of a seat selection, calculated by {@link TicketBookingSystem}.
 *
 * @param showtimeId      showtime the seats belong to
 * @param pricingStrategy name of the pricing strategy that was applied
 * @param tickets         one line per seat, in the order the seats were requested
 * @param total           amount to charge for all tickets, rounded to two decimal places
 */
public record PriceQuote(String showtimeId, String pricingStrategy, List<TicketLine> tickets, double total) {

    /**
     * Copies the ticket lines so the quote cannot change after it is created.
     */
    public PriceQuote {
        tickets = List.copyOf(tickets);
    }

    /**
     * Price of one seat including its add-ons.
     *
     * @param seatId      seat label
     * @param tier        seat tier used by the pricing strategy
     * @param seatPrice   seat price before add-ons
     * @param addOns      add-ons applied to this ticket
     * @param total       seat price plus add-ons, rounded to two decimal places
     * @param description ticket description including the add-ons
     */
    public record TicketLine(
            String seatId,
            SeatTier tier,
            double seatPrice,
            List<AddOnLine> addOns,
            double total,
            String description) {

        /**
         * Copies the add-on lines so the ticket line cannot change after it is created.
         */
        public TicketLine {
            addOns = List.copyOf(addOns);
        }
    }

    /**
     * Price of one add-on on one ticket.
     *
     * @param key   add-on key, for example {@code "popcorn"}
     * @param price amount the add-on adds to the ticket
     */
    public record AddOnLine(String key, double price) {
    }
}
