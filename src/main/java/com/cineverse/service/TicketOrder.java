package com.cineverse.service;

import com.cineverse.pattern.decorator.AddOn;
import com.cineverse.pattern.strategy.PricingStrategy;

import java.util.List;

/**
 * What a customer wants to buy.
 *
 * @param showtimeId      showtime identifier
 * @param seatIds         seat labels; repeated labels count once
 * @param pricingStrategy pricing rule for every seat
 * @param addOnKeys       add-ons for every ticket, see {@link AddOn}; {@code null} means none
 */
public record TicketOrder(
        String showtimeId,
        List<String> seatIds,
        PricingStrategy pricingStrategy,
        List<String> addOnKeys) {
}
