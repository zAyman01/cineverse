
package com.cineverse.pattern.strategy;

import com.cineverse.model.SeatTier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class PricingStrategyValidationTest {

    @Test
    void shouldRejectNegativeBasePrice() {
        StandardPricingStrategy strategy =
                new StandardPricingStrategy();

        assertThrows(IllegalArgumentException.class, () ->
                strategy.calculateSeatPrice(
                        -100.0,
                        1.0,
                        SeatTier.STANDARD
                )
        );
    }

    @Test
    void shouldRejectNegativeHallMultiplier() {
        StandardPricingStrategy strategy =
                new StandardPricingStrategy();

        assertThrows(IllegalArgumentException.class, () ->
                strategy.calculateSeatPrice(
                        100.0,
                        -1.0,
                        SeatTier.STANDARD
                )
        );
    }

    @Test
    void shouldRejectNullSeatTier() {
        StandardPricingStrategy strategy =
                new StandardPricingStrategy();

        assertThrows(IllegalArgumentException.class, () ->
                strategy.calculateSeatPrice(
                        100.0,
                        1.0,
                        null
                )
        );
    }

    @Test
    void shouldRejectInvalidDiscountRate() {
        assertThrows(IllegalArgumentException.class, () ->
                new StudentDiscountStrategy(1.5)
        );
    }

    @Test
    void shouldRejectNegativeSurgeRate() {
        assertThrows(IllegalArgumentException.class, () ->
                new WeekendSurgePricingStrategy(-0.2)
        );
    }
}
