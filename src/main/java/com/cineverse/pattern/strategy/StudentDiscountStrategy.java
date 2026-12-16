
package com.cineverse.pattern.strategy;

import com.cineverse.model.SeatTier;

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

    @Override
    public String getStrategyName() {
        return "Student Discount";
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
