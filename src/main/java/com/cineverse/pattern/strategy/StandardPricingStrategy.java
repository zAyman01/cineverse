package com.cineverse.pattern.strategy;

/**
 * Charges the regular price without any discount or surcharge.
 */
// [Pattern: Strategy - ConcreteStrategy] Price rule: regular price, unchanged.
public class StandardPricingStrategy extends AbstractPricingStrategy {

    /** Creates the strategy. */
    public StandardPricingStrategy() {
        super("Standard Pricing",
                "Standard ticket pricing based on the movie price, hall type, and seat category.");
    }

    /** {@inheritDoc} */
    @Override
    protected double applyRule(double regularPrice) {
        return regularPrice;
    }

    /** {@inheritDoc} */
    @Override
    protected String describeRule() {
        return "no discount or surcharge";
    }
}
