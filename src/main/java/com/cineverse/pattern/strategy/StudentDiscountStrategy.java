
package com.cineverse.pattern.strategy;

import com.cineverse.model.SeatTier;
import com.cineverse.util.PatternTraceLogger;

/**
 * Applies special pricing for eligible student customers.
 *
 * @author CineVerse Team
 */
// [Pattern: Strategy - ConcreteStrategy]
public class StudentDiscountStrategy implements PricingStrategy {

    private final double discountRate;

    /**
     * Creates a student discount pricing strategy.
     *
     * @param discountRate the discount rate between 0.0 and 1.0
     */
    public StudentDiscountStrategy(double discountRate) {
        if (!Double.isFinite(discountRate)
                || discountRate < 0.0
                || discountRate > 1.0) {
            throw new IllegalArgumentException(
                    "Discount rate must be between 0.0 and 1.0."
            );
        }

        this.discountRate = discountRate;
    }

    /**
     * Returns the name of this pricing strategy.
     *
     * @return Student Discount
     */
    @Override
    public String getStrategyName() {
        return "Student Discount";
    }

    /**
     * Returns a description of student discount pricing.
     *
     * @return the strategy description
     */
    @Override
    public String getDescription() {
        return "Discounted ticket pricing for eligible student customers.";
    }

    /**
     * Calculates the discounted student seat price.
     *
     * @param basePrice the base movie ticket price
     * @param hallMultiplier the theater hall price multiplier
     * @param seatTier the selected seat category
     * @return the discounted ticket price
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

        double discountedPrice =
                regularPrice * (1.0 - discountRate);

        double finalPrice = Math.round(discountedPrice * 100.0) / 100.0;

        PatternTraceLogger.getInstance().record(
                "Strategy",
                "StudentDiscountStrategy",
                "Calculated student ticket price: " + finalPrice
                        + " (basePrice=" + basePrice
                        + ", hallMultiplier=" + hallMultiplier
                        + ", seatTier=" + seatTier
                        + ", discountRate=" + discountRate + ")"
        );

        return finalPrice;
    }
}
