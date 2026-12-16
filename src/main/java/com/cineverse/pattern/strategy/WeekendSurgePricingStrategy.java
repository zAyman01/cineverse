
package com.cineverse.pattern.strategy;

import com.cineverse.model.SeatTier;
import com.cineverse.util.PatternTraceLogger;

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

    /**
     * Returns the name of this pricing strategy.
     *
     * @return Weekend Surge Pricing
     */
    @Override
    public String getStrategyName() {
        return "Weekend Surge Pricing";
    }

    /**
     * Returns a description of weekend surge pricing.
     *
     * @return the strategy description
     */
    @Override
    public String getDescription() {
        return "Additional ticket pricing for weekend movie showtimes.";
    }

    /**
     * Calculates the increased weekend seat price.
     *
     * @param basePrice the base movie ticket price
     * @param hallMultiplier the theater hall price multiplier
     * @param seatTier the selected seat category
     * @return the increased ticket price
     */
    @Override
    public double calculateSeatPrice(
            double basePrice,
            double hallMultiplier,
            SeatTier seatTier
    ) {
        if (!Double.isFinite(basePrice) || basePrice < 0.0) {
            throw new IllegalArgumentException(
                    "Base price must be finite and non-negative."
            );
        }

        if (!Double.isFinite(hallMultiplier) || hallMultiplier < 0.0) {
            throw new IllegalArgumentException(
                    "Hall multiplier must be finite and non-negative."
            );
        }

        if (seatTier == null) {
            throw new IllegalArgumentException(
                    "Seat tier cannot be null."
            );
        }

        double regularPrice = basePrice
                * hallMultiplier
                * seatTier.getPriceMultiplier();

        double increasedPrice =
                regularPrice * (1.0 + surgeRate);

        double finalPrice = Math.round(increasedPrice * 100.0) / 100.0;

        PatternTraceLogger.getInstance().record(
                "Strategy",
                "WeekendSurgePricingStrategy",
                "Calculated weekend ticket price: " + finalPrice
                        + " (basePrice=" + basePrice
                        + ", hallMultiplier=" + hallMultiplier
                        + ", seatTier=" + seatTier
                        + ", surgeRate=" + surgeRate + ")"
        );

        return finalPrice;
    }
}
