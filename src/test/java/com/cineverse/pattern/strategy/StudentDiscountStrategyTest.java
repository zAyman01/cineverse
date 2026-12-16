
package com.cineverse.pattern.strategy;

import com.cineverse.model.SeatTier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StudentDiscountStrategyTest {

    @Test
    void shouldApplyStudentDiscount() {
        StudentDiscountStrategy strategy =
                new StudentDiscountStrategy(0.15);

        double price = strategy.calculateSeatPrice(
                100.0,
                1.0,
                SeatTier.STANDARD
        );

        assertEquals(85.0, price, 0.001);
    }

    @Test
    void shouldApplyDiscountAfterSeatMultiplier() {
        StudentDiscountStrategy strategy =
                new StudentDiscountStrategy(0.15);

        double price = strategy.calculateSeatPrice(
                100.0,
                1.0,
                SeatTier.VIP_RECLINER
        );

        assertEquals(114.75, price, 0.001);
    }
}
