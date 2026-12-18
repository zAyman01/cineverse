package com.cineverse.pattern.strategy;

import com.cineverse.model.SeatTier;
import com.cineverse.util.Money;
import com.cineverse.util.PatternTraceLogger;
import com.cineverse.util.Validate;

/**
 * The steps every pricing strategy shares: check the input, calculate the regular price, round and
 * trace. A concrete strategy only supplies its own rule in {@link #applyRule(double)}.
 */
// [Pattern: Strategy - AbstractStrategy] Shared base of the pricing strategies.
public abstract class AbstractPricingStrategy implements PricingStrategy {

    private final String strategyName;
    private final String description;

    /**
     * Creates the shared part of a strategy.
     *
     * @param strategyName name shown to the user
     * @param description  short explanation shown to the user
     */
    protected AbstractPricingStrategy(String strategyName, String description) {
        this.strategyName = strategyName;
        this.description = description;
    }

    /**
     * Applies the rule that makes this strategy different from the others.
     *
     * @param regularPrice base price x hall multiplier x seat tier multiplier
     * @return the price to charge, before rounding
     */
    protected abstract double applyRule(double regularPrice);

    /**
     * Describes the rule for the pattern trace.
     *
     * @return short text such as {@code "discountRate=0.2"}
     */
    protected abstract String describeRule();

    /** {@inheritDoc} */
    @Override
    public final double calculateSeatPrice(double basePrice, double hallMultiplier, SeatTier seatTier) {
        Validate.requireNonNegative(basePrice, "Base price");
        Validate.requireNonNegative(hallMultiplier, "Hall multiplier");
        Validate.requirePresent(seatTier, "Seat tier");

        double regularPrice = basePrice * hallMultiplier * seatTier.getPriceMultiplier();
        double finalPrice = Money.round(applyRule(regularPrice));

        PatternTraceLogger.getInstance().record("Strategy", getClass().getSimpleName(),
                "Calculated ticket price: " + finalPrice
                        + " (basePrice=" + basePrice
                        + ", hallMultiplier=" + hallMultiplier
                        + ", seatTier=" + seatTier
                        + ", " + describeRule() + ")");
        return finalPrice;
    }

    /** {@inheritDoc} */
    @Override
    public String getStrategyName() {
        return strategyName;
    }

    /** {@inheritDoc} */
    @Override
    public String getDescription() {
        return description;
    }

    /**
     * Checks a discount rate.
     *
     * @param discountRate part of the price to take off
     * @return the rate
     * @throws IllegalArgumentException if the rate is not between 0.0 and 1.0
     */
    protected static double requireDiscountRate(double discountRate) {
        Validate.requireNonNegative(discountRate, "Discount rate");
        if (discountRate > 1) {
            throw new IllegalArgumentException("Discount rate must be between 0.0 and 1.0, got: " + discountRate);
        }
        return discountRate;
    }
}
