package com.cineverse.pattern.strategy;

import com.cineverse.util.Validate;

/**
 * Raises the price of weekend showtimes.
 */
// [Pattern: Strategy - ConcreteStrategy] Price rule: regular price x (1 + surgeRate).
public class WeekendSurgePricingStrategy extends AbstractPricingStrategy {

    private final double surgeRate;

    /**
     * Creates the strategy.
     *
     * @param surgeRate part of the price added on top; {@code 0.20} is 20% more
     * @throws IllegalArgumentException if the rate is negative or not finite
     */
    public WeekendSurgePricingStrategy(double surgeRate) {
        super("Weekend Surge Pricing", "Additional ticket pricing for weekend movie showtimes.");
        this.surgeRate = Validate.requireNonNegative(surgeRate, "Surge rate");
    }

    /** {@inheritDoc} */
    @Override
    protected double applyRule(double regularPrice) {
        return regularPrice * (1 + surgeRate);
    }

    /** {@inheritDoc} */
    @Override
    protected String describeRule() {
        return "surgeRate=" + surgeRate;
    }
}
