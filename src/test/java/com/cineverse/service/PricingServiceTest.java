package com.cineverse.service;

import com.cineverse.model.Seat;
import com.cineverse.model.SeatTier;
import com.cineverse.model.Showtime;
import com.cineverse.model.movie.MovieDetails;
import com.cineverse.model.movie.MovieFactory;
import com.cineverse.model.movie.MovieGenre;
import com.cineverse.model.theater.TheaterFactory;
import com.cineverse.model.theater.TheaterType;
import com.cineverse.pattern.decorator.AddOn;
import com.cineverse.pattern.strategy.LoyaltyPricingStrategy;
import com.cineverse.pattern.strategy.MatineePricingStrategy;
import com.cineverse.pattern.strategy.PricingStrategy;
import com.cineverse.pattern.strategy.StandardPricingStrategy;
import com.cineverse.pattern.strategy.StudentDiscountStrategy;
import com.cineverse.pattern.strategy.WeekendSurgePricingStrategy;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Unit tests for {@link PricingService}. */
class PricingServiceTest {

    /** Action movie in IMAX: 100 EGP x 1.10 genre x 1.45 hall = 159.50 EGP. */
    private final Showtime showtime = new Showtime(
            "ST-1",
            MovieFactory.createMovie("MV-1",
                new MovieDetails(MovieGenre.ACTION, "Action", 120, null), 100.0),
            TheaterFactory.createTheater(TheaterType.IMAX, "TH-1", "IMAX", "Cairo"),
            LocalDateTime.of(2030, 1, 1, 12, 0));
    private final Seat standardSeat = new Seat("B1", "B", 1, SeatTier.STANDARD);
    private final Seat coupleSeat = new Seat("J1", "J", 1, SeatTier.COUPLE);

    @Test
    @DisplayName("The standard strategy matches the showtime price and adds the seat tier")
    void pricesSeatTiers() {
        assertEquals(159.50, showtime.getBaseTicketPrice(), 0.001);
        assertEquals(159.50, seatPrice(new StandardPricingStrategy(), standardSeat), 0.001);
        assertEquals(239.25, seatPrice(new StandardPricingStrategy(), coupleSeat), 0.001);
    }

    @Test
    @DisplayName("Every strategy changes the price in its own way")
    void usesChosenStrategy() {
        assertEquals(127.60, seatPrice(new MatineePricingStrategy(0.20), standardSeat), 0.001);
        assertEquals(191.40, seatPrice(new WeekendSurgePricingStrategy(0.20), standardSeat), 0.001);
        assertEquals(135.58, seatPrice(new StudentDiscountStrategy(0.15), standardSeat), 0.001);
        assertEquals(143.55, seatPrice(new LoyaltyPricingStrategy(0.10), standardSeat), 0.001);
    }

    @Test
    @DisplayName("An order adds every add-on to every seat and sums the tickets")
    void pricesOrder() {
        PricingService.PricedOrder order = new PricingService(new StandardPricingStrategy())
                .priceOrder(showtime, List.of(standardSeat, coupleSeat), List.of(AddOn.POPCORN, AddOn.THREE_D));

        PriceQuote quote = order.quote();
        assertEquals(2, quote.tickets().size());
        assertEquals(List.of(new PriceQuote.AddOnLine("popcorn", 50.0), new PriceQuote.AddOnLine("3d", 30.0)),
                quote.tickets().get(0).addOns());
        assertEquals(159.50 + 239.25 + 2 * 80.0, quote.total(), 0.001);
        assertEquals(quote.total(), order.ticket().getPrice(), 0.001);
        assertTrue(order.ticket().getDescription().contains("Seat: J1"));
    }

    @Test
    @DisplayName("A pricing strategy is required")
    void requiresStrategy() {
        assertThrows(IllegalArgumentException.class, () -> new PricingService(null));
    }

    private double seatPrice(PricingStrategy strategy, Seat seat) {
        return new PricingService(strategy).calculateSeatPrice(showtime, seat);
    }
}
