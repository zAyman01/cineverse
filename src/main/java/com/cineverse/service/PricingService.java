
package com.cineverse.service;

import com.cineverse.model.SeatTier;
import com.cineverse.pattern.strategy.PricingStrategy;

import java.util.Objects;


public class PricingService {

    private PricingStrategy pricingStrategy;

    public PricingService(PricingStrategy pricingStrategy) {
        setPricingStrategy(pricingStrategy);
    }

 
    public void setPricingStrategy(PricingStrategy pricingStrategy) {
        this.pricingStrategy = Objects.requireNonNull(
                pricingStrategy,
                "Pricing strategy cannot be null."
        );
    }


    public PricingStrategy getPricingStrategy() {
        return pricingStrategy;
    }


    public double calculatePrice(
            double basePrice,
            double hallMultiplier,
            SeatTier seatTier
    ) {
        return pricingStrategy.calculateSeatPrice(
                basePrice,
                hallMultiplier,
                seatTier
        );
    }
}
