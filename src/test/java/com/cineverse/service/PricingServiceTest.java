
package com.cineverse.service;

import com.cineverse.model.Seat;
import com.cineverse.model.SeatTier;
import com.cineverse.model.Showtime;
import com.cineverse.model.movie.MovieFactory;
import com.cineverse.model.movie.MovieGenre;
import com.cineverse.model.theater.TheaterFactory;
import com.cineverse.model.theater.TheaterType;
import com.cineverse.pattern.strategy.MatineePricingStrategy;
import com.cineverse.pattern.strategy.StandardPricingStrategy;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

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

    @Test
    void shouldCalculateShowtimeSeatPrice() {
        Showtime showtime = new Showtime(
                "ST-1",
                MovieFactory.createMovie(MovieGenre.ACTION, "MV-1", "Action", 120, null, 100.0),
                TheaterFactory.createTheater(TheaterType.IMAX, "TH-1", "IMAX", "Cairo"),
                LocalDateTime.of(2030, 1, 1, 12, 0)
        );
        Seat standard = new Seat("A1", "A", 1, SeatTier.STANDARD);
        Seat couple = new Seat("A2", "A", 2, SeatTier.COUPLE);
        PricingService service = new PricingService(new StandardPricingStrategy());

        assertEquals(
                showtime.getBaseTicketPrice(),
                service.calculateShowtimeSeatPrice(showtime, standard),
                0.001
        );
        assertEquals(239.25, service.calculateShowtimeSeatPrice(showtime, couple), 0.001);

        service.setPricingStrategy(new MatineePricingStrategy(0.20));
        assertEquals(191.40, service.calculateShowtimeSeatPrice(showtime, couple), 0.001);

        assertThrows(NullPointerException.class,
                () -> service.calculateShowtimeSeatPrice(null, standard));
        assertThrows(NullPointerException.class,
                () -> service.calculateShowtimeSeatPrice(showtime, null));
    }
}
