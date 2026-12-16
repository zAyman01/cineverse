
package com.cineverse.pattern.strategy;

import com.cineverse.model.SeatTier;

/**
 * Defines interchangeable pricing algorithms for CineVerse tickets.
 *
 * <p>Each implementation applies a different pricing rule
 * considering the base price, hall multiplier, and seat tier.
 *
 * @author CineVerse Team
 */
// [Pattern: Strategy - Strategy Interface]
public interface PricingStrategy {

    /**
     * Returns the name of the pricing strategy.
     *
     * @return the strategy display name
     */
    String getStrategyName();

    /**
     * Returns a description of the pricing strategy.
     *
     * @return the strategy description
     */
    String getDescription();

    /**
     * Calculates the final price of a seat.
     *
     * @param basePrice the base movie ticket price
     * @param hallMultiplier the theater hall price multiplier
     * @param seatTier the selected seat category
     * @return the calculated seat price
     */
    double calculateSeatPrice(
            double basePrice,
            double hallMultiplier,
            SeatTier seatTier
    );
}
