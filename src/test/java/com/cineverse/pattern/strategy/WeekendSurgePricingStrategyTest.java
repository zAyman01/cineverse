
package com.cineverse.pattern.strategy;

import com.cineverse.model.SeatTier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WeekendSurgePricingStrategyTest {

    @Test
    void shouldApplyWeekendSurge() {
        WeekendSurgePricingStrategy strategy =
                new WeekendSurgePricingStrategy(0.25);

        double price = strategy.calculateSeatPrice(
                100.0,
                1.0,
                SeatTier.STANDARD
        );

        assertEquals(125.0, price, 0.001);
    }

    @Test
    void shouldApplySurgeAfterSeatMultiplier() {
        WeekendSurgePricingStrategy strategy =
                new WeekendSurgePricingStrategy(0.25);

        double price = strategy.calculateSeatPrice(
                100.0,
                1.0,
                SeatTier.VIP_RECLINER
        );

        assertEquals(168.75, price, 0.001);
    }
}
