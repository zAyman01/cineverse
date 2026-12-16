
package com.cineverse.pattern.strategy;

import com.cineverse.model.SeatTier;
import com.cineverse.util.PatternTraceLogger;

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
     * Returns a description of standard pricing.
     *
     * @return the strategy description
     */
    @Override
    public String getDescription() {
        return "Standard ticket pricing based on the movie price, "
                + "hall type, and seat category.";
    }

    /**
     * Calculates the standard seat price.
     *
     * @param basePrice the base movie ticket price
     * @param hallMultiplier the theater hall price multiplier
     * @param seatTier the selected seat category
     * @return the final standard ticket price
     */
    @Override
    public double calculateSeatPrice(
            double basePrice,
            double hallMultiplier,
            SeatTier seatTier
    ) {
        if (!Double.isFinite(basePrice) || basePrice < 0) {
            throw new IllegalArgumentException(
                    "Base price must be finite and non-negative."
            );
        }

        if (!Double.isFinite(hallMultiplier) || hallMultiplier < 0) {
            throw new IllegalArgumentException(
                    "Hall multiplier must be finite and non-negative."
            );
        }

        if (seatTier == null) {
            throw new IllegalArgumentException(
                    "Seat tier cannot be null."
            );
        }

        double price = basePrice
                * hallMultiplier
                * seatTier.getPriceMultiplier();

        double finalPrice = Math.round(price * 100.0) / 100.0;

        PatternTraceLogger.getInstance().record(
                "Strategy",
                "StandardPricingStrategy",
                "Calculated standard ticket price: " + finalPrice
                        + " (basePrice=" + basePrice
                        + ", hallMultiplier=" + hallMultiplier
                        + ", seatTier=" + seatTier + ")"
        );

        return finalPrice;
    }
}
