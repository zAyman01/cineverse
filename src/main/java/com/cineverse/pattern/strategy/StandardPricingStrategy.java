
package com.cineverse.pattern.strategy;

import com.cineverse.model.SeatTier;

/**
 * Applies standard ticket pricing without additional discounts or surcharges.
 *
 * @author CineVerse Team
 */
// [Pattern: Strategy - ConcreteStrategy]
public class StandardPricingStrategy implements PricingStrategy {

    /**
     * Returns the name of this pricing strategy.
     *
     * @return the strategy name
     */
    @Override
    public String getStrategyName() {
        return "Standard Pricing";
    }

    /**
     * Calculates the standard seat price using the seat tier multiplier.
     *
     * @param showtimeBasePrice the base price calculated by Showtime
     * @param seatTier the selected seat category
     * @return the final standard ticket price
     */
    @Override
    public double calculateSeatPrice(
            double showtimeBasePrice,
            SeatTier seatTier
    ) {
        if (!Double.isFinite(showtimeBasePrice) || showtimeBasePrice < 0) {
            throw new IllegalArgumentException(
                    "Showtime base price must be finite and non-negative."
            );
        }

        if (seatTier == null) {
            throw new IllegalArgumentException(
                    "Seat tier cannot be null."
            );
        }

        double price = showtimeBasePrice * seatTier.getPriceMultiplier();

        return Math.round(price * 100.0) / 100.0;
    }
}
