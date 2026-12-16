
package com.cineverse.pattern.strategy;

import com.cineverse.model.SeatTier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MatineePricingStrategyTest {

    @Test
    void shouldApplyMatineeDiscount() {
        MatineePricingStrategy strategy =
                new MatineePricingStrategy(0.20);

        double price = strategy.calculateSeatPrice(
                100.0,
                1.0,
                SeatTier.STANDARD
        );

        assertEquals(80.0, price, 0.001);
    }

    @Test
    void shouldApplyDiscountAfterSeatMultiplier() {
        MatineePricingStrategy strategy =
                new MatineePricingStrategy(0.20);

        double price = strategy.calculateSeatPrice(
                100.0,
                1.0,
                SeatTier.VIP_RECLINER
        );

        assertEquals(108.0, price, 0.001);
    }
}
