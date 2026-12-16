
package com.cineverse.pattern.strategy;

import com.cineverse.model.SeatTier;

/**
 * Applies additional pricing during weekend movie showtimes.
 *
 * @author CineVerse Team
 */
// [Pattern: Strategy - ConcreteStrategy]
public class WeekendSurgePricingStrategy implements PricingStrategy {

    private final double surgeRate;

    /**
     * Creates a weekend surge pricing strategy.
     *
     * @param surgeRate the surcharge rate, greater than or equal to zero
     */
    public WeekendSurgePricingStrategy(double surgeRate) {
        if (!Double.isFinite(surgeRate) || surgeRate < 0.0) {
            throw new IllegalArgumentException(
                    "Surge rate must be finite and non-negative."
            );
        }

        this.surgeRate = surgeRate;
    }

    @Override
    public String getStrategyName() {
        return "Weekend Surge Pricing";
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

        double increasedPrice =
                regularPrice * (1.0 + surgeRate);

        return Math.round(increasedPrice * 100.0) / 100.0;
    }
}
