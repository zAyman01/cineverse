package com.cineverse.pattern.strategy;

/**
 * Lowers the price for loyalty members.
 */
// [Pattern: Strategy - ConcreteStrategy] Price rule: regular price x (1 - discountRate).
public class LoyaltyPricingStrategy extends AbstractPricingStrategy {

    private final double discountRate;

    /**
     * Creates the strategy.
     *
     * @param discountRate part of the price taken off, from {@code 0.0} to {@code 1.0}; {@code 0.20} is 20% off
     * @throws IllegalArgumentException if the rate is not between 0.0 and 1.0
     */
    public LoyaltyPricingStrategy(double discountRate) {
        super("Loyalty Pricing", "Discounted ticket pricing for eligible loyalty customers.");
        this.discountRate = requireDiscountRate(discountRate);
    }

    /** {@inheritDoc} */
    @Override
    protected double applyRule(double regularPrice) {
        return regularPrice * (1 - discountRate);
    }

    /** {@inheritDoc} */
    @Override
    protected String describeRule() {
        return "discountRate=" + discountRate;
    }
}
