
package com.cineverse.pattern.strategy;

import com.cineverse.model.SeatTier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StandardPricingStrategyTest {

    private final StandardPricingStrategy strategy =
            new StandardPricingStrategy();

    @Test
    void shouldCalculateStandardSeatPrice() {
        double price = strategy.calculateSeatPrice(
                100.0,
                1.5,
                SeatTier.STANDARD
        );

        assertEquals(150.0, price, 0.001);
    }

    @Test
    void shouldApplySeatTierMultiplier() {
        double price = strategy.calculateSeatPrice(
                100.0,
                1.0,
                SeatTier.VIP_RECLINER
        );

        assertEquals(135.0, price, 0.001);
    }
}
