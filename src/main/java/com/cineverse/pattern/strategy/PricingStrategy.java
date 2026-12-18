package com.cineverse.pattern.strategy;

import com.cineverse.model.SeatTier;

/**
 * A rule for calculating the price of one seat. The customer chooses a strategy at checkout, so
 * the rule can change without changing the booking code.
 */
// [Pattern: Strategy - Strategy Interface] Implemented by every pricing rule.
public interface PricingStrategy {

    /**
     * Returns the name shown to the user.
     *
     * @return strategy name
     */
    String getStrategyName();

    /**
     * Returns a short explanation shown to the user.
     *
     * @return strategy description
     */
    String getDescription();

    /**
     * Calculates the price of one seat.
     *
     * @param basePrice      movie price including the genre surcharge
     * @param hallMultiplier price multiplier of the hall
     * @param seatTier       comfort tier of the seat
     * @return the price in EGP, rounded to two decimal places
     * @throws IllegalArgumentException if a number is negative or not finite, or the tier is missing
     */
    double calculateSeatPrice(double basePrice, double hallMultiplier, SeatTier seatTier);
}
