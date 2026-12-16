
package com.cineverse.pattern.strategy;

import com.cineverse.model.SeatTier;

/**
 * Applies loyalty-based discounts to eligible customers.
 *
 * @author CineVerse Team
 */
// [Pattern: Strategy - ConcreteStrategy]
public class LoyaltyPricingStrategy implements PricingStrategy {

    private final double discountRate;

    /**
     * Creates a loyalty pricing strategy.
     *
     * @param discountRate the discount rate between 0.0 and 1.0
     */
    public LoyaltyPricingStrategy(double discountRate) {
        if (!Double.isFinite(discountRate)
                || discountRate < 0.0
                || discountRate > 1.0) {
            throw new IllegalArgumentException(
                    "Discount rate must be between 0.0 and 1.0."
            );
        }

        this.discountRate = discountRate;
    }

    @Override
    public String getStrategyName() {
        return "Loyalty Pricing";
    }

    @Override
    public double calculateSeatPrice(
            double showtimeBasePrice,
            SeatTier seatTier
    ) {
        if (!Double.isFinite(showtimeBasePrice)
                || showtimeBasePrice < 0.0) {
            throw new IllegalArgumentException(
                    "Showtime base price must be finite and non-negative."
            );
        }

        if (seatTier == null) {
            throw new IllegalArgumentException(
                    "Seat tier cannot be null."
            );
        }

        double regularPrice =
                showtimeBasePrice * seatTier.getPriceMultiplier();

        double discountedPrice =
                regularPrice * (1.0 - discountRate);

        return Math.round(discountedPrice * 100.0) / 100.0;
    }
}
