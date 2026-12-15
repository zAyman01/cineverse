
package com.cineverse.pattern.strategy;

import com.cineverse.model.SeatTier;

/**
 * Defines interchangeable pricing algorithms for CineVerse tickets.
 *
 * <p>Each implementation applies a different pricing rule while
 * considering the showtime base price and the selected seat tier.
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
     * Calculates the final price of a seat.
     *
     * @param showtimeBasePrice the base ticket price calculated by Showtime
     * @param seatTier the selected seat category
     * @return the calculated seat price
     */
    double calculateSeatPrice(
            double showtimeBasePrice,
            SeatTier seatTier
    );
}
