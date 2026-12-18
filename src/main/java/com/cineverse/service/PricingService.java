package com.cineverse.service;

import com.cineverse.model.Seat;
import com.cineverse.model.Showtime;
import com.cineverse.pattern.decorator.AddOn;
import com.cineverse.pattern.decorator.BaseMovieTicket;
import com.cineverse.pattern.decorator.GroupTicket;
import com.cineverse.pattern.decorator.TicketComponent;
import com.cineverse.pattern.strategy.PricingStrategy;
import com.cineverse.util.Money;
import com.cineverse.util.Validate;

import java.util.ArrayList;
import java.util.List;

/**
 * Calculates the price of an order with the pricing strategy the customer chose.
 */
// [Pattern: Strategy - Context] Uses a PricingStrategy without knowing which one it is.
public class PricingService {

    /**
     * A priced order.
     *
     * @param ticket ticket that covers every seat, stored in the booking
     * @param quote  itemized price shown to the customer
     */
    public record PricedOrder(TicketComponent ticket, PriceQuote quote) {
    }

    private final PricingStrategy pricingStrategy;

    /**
     * Creates the service.
     *
     * @param pricingStrategy strategy used for every seat
     * @throws IllegalArgumentException if the strategy is {@code null}
     */
    public PricingService(PricingStrategy pricingStrategy) {
        this.pricingStrategy = Validate.requirePresent(pricingStrategy, "Pricing strategy");
    }

    /**
     * Calculates the price of one seat without add-ons.
     *
     * @param showtime showtime the seat belongs to
     * @param seat     seat to price
     * @return price in EGP
     */
    public double calculateSeatPrice(Showtime showtime, Seat seat) {
        return pricingStrategy.calculateSeatPrice(
                showtime.getMovie().getPriceWithSurcharge(),
                showtime.getTheaterHall().getPriceMultiplier(),
                seat.getTier());
    }

    /**
     * Prices every seat and adds the chosen add-ons to each ticket.
     *
     * @param showtime showtime the seats belong to
     * @param seats    seats to price
     * @param addOns   add-ons for every ticket; a repeated add-on is charged each time
     * @return the combined ticket and the itemized price
     */
    public PricedOrder priceOrder(Showtime showtime, List<Seat> seats, List<AddOn> addOns) {
        List<TicketComponent> tickets = new ArrayList<>();
        List<PriceQuote.TicketLine> ticketLines = new ArrayList<>();
        for (Seat seat : seats) {
            double seatPrice = calculateSeatPrice(showtime, seat);
            TicketComponent ticket =
                    new BaseMovieTicket(showtime.getMovie().getTitle(), seat.getSeatId(), seatPrice);

            List<PriceQuote.AddOnLine> addOnLines = new ArrayList<>();
            for (AddOn addOn : addOns) {
                double priceBefore = ticket.getPrice();
                ticket = addOn.addTo(ticket);
                addOnLines.add(new PriceQuote.AddOnLine(
                        addOn.getKey(), Money.round(ticket.getPrice() - priceBefore)));
            }

            tickets.add(ticket);
            ticketLines.add(new PriceQuote.TicketLine(seat.getSeatId(), seat.getTier(), seatPrice,
                    addOnLines, Money.round(ticket.getPrice()), ticket.getDescription()));
        }
        TicketComponent groupTicket = new GroupTicket(tickets);
        return new PricedOrder(groupTicket, new PriceQuote(showtime.getId(),
                pricingStrategy.getStrategyName(), ticketLines, groupTicket.getPrice()));
    }
}
