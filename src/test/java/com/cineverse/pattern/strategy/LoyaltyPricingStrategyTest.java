
package com.cineverse.pattern.strategy;

import com.cineverse.model.SeatTier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LoyaltyPricingStrategyTest {

    @Test
    void shouldApplyLoyaltyDiscount() {
        LoyaltyPricingStrategy strategy =
                new LoyaltyPricingStrategy(0.10);

        double price = strategy.calculateSeatPrice(
                100.0,
                1.0,
                SeatTier.STANDARD
        );

        assertEquals(90.0, price, 0.001);
    }

    @Test
    void shouldApplyDiscountAfterSeatMultiplier() {
        LoyaltyPricingStrategy strategy =
                new LoyaltyPricingStrategy(0.10);

        double price = strategy.calculateSeatPrice(
                100.0,
                1.0,
                SeatTier.VIP_RECLINER
        );

        assertEquals(121.5, price, 0.001);
    }
}
