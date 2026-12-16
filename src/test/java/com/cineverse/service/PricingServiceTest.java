
package com.cineverse.service;

import com.cineverse.model.SeatTier;
import com.cineverse.pattern.strategy.MatineePricingStrategy;
import com.cineverse.pattern.strategy.StandardPricingStrategy;
import org.junit.jupiter.api.Test;

import com.cineverse.pattern.strategy.WeekendSurgePricingStrategy;
import com.cineverse.pattern.strategy.StudentDiscountStrategy;
import com.cineverse.pattern.strategy.LoyaltyPricingStrategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;


class PricingServiceTest {

    @Test
    void shouldCalculatePriceUsingStandardStrategy() {
        PricingService service =
                new PricingService(new StandardPricingStrategy());

        double price = service.calculatePrice(
                100.0,
                1.0,
                SeatTier.STANDARD
        );

        assertEquals(100.0, price, 0.001);
    }

    @Test
    void shouldCalculatePriceUsingMatineeStrategy() {
        PricingService service =
                new PricingService(new MatineePricingStrategy(0.20));

        double price = service.calculatePrice(
                100.0,
                1.0,
                SeatTier.STANDARD
        );

        assertEquals(80.0, price, 0.001);
    }

    @Test
void shouldCalculatePriceUsingWeekendSurgeStrategy() {
    PricingService service =
            new PricingService(new WeekendSurgePricingStrategy(0.25));

    double price = service.calculatePrice(
            100.0, 1.0, SeatTier.STANDARD
    );

    assertEquals(125.0, price, 0.001);
}

@Test
void shouldCalculatePriceUsingStudentDiscountStrategy() {
    PricingService service =
            new PricingService(new StudentDiscountStrategy(0.15));

    double price = service.calculatePrice(
            100.0, 1.0, SeatTier.STANDARD
    );

    assertEquals(85.0, price, 0.001);
}

@Test
void shouldCalculatePriceUsingLoyaltyPricingStrategy() {
    PricingService service =
            new PricingService(new LoyaltyPricingStrategy(0.10));

    double price = service.calculatePrice(
            100.0, 1.0, SeatTier.STANDARD
    );

    assertEquals(90.0, price, 0.001);
}

    @Test
    void shouldAllowChangingPricingStrategy() {
        PricingService service =
                new PricingService(new StandardPricingStrategy());

        service.setPricingStrategy(
                new MatineePricingStrategy(0.20)
        );

        double price = service.calculatePrice(
                100.0,
                1.0,
                SeatTier.STANDARD
        );

        assertEquals(80.0, price, 0.001);
    }

    @Test
    void shouldReturnCurrentPricingStrategy() {
        StandardPricingStrategy strategy =
                new StandardPricingStrategy();

        PricingService service = new PricingService(strategy);

        assertEquals(strategy, service.getPricingStrategy());
    }

    @Test
    void shouldRejectNullStrategy() {
        assertThrows(
                NullPointerException.class,
                () -> new PricingService(null)
        );
    }

    @Test
void shouldRejectNullWhenChangingStrategy() {
    PricingService service =
            new PricingService(new StandardPricingStrategy());

    assertThrows(
            NullPointerException.class,
            () -> service.setPricingStrategy(null)
    );

    assertEquals(
            "Standard Pricing",
            service.getPricingStrategy().getStrategyName()
    );
}
}
