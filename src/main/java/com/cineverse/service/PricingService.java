package com.cineverse.service;

import com.cineverse.model.Seat;
import com.cineverse.model.SeatTier;
import com.cineverse.model.Showtime;
import com.cineverse.pattern.strategy.PricingStrategy;

import java.util.Objects;

/**
 * Calculates ticket prices using the currently selected {@link PricingStrategy}.
 */
// [Pattern: Strategy - Context]
public class PricingService {

    private PricingStrategy pricingStrategy;

    /**
     * Creates a pricing service.
     *
     * @param pricingStrategy initial pricing strategy
     * @throws NullPointerException if the strategy is null
     */
    public PricingService(PricingStrategy pricingStrategy) {
        setPricingStrategy(pricingStrategy);
    }

    /**
     * Replaces the active pricing strategy.
     *
     * @param pricingStrategy new pricing strategy
     * @throws NullPointerException if the strategy is null
     */
    public void setPricingStrategy(PricingStrategy pricingStrategy) {
        this.pricingStrategy = Objects.requireNonNull(
                pricingStrategy,
                "Pricing strategy cannot be null."
        );
    }

    /**
     * Returns the active pricing strategy.
     *
     * @return active pricing strategy
     */
    public PricingStrategy getPricingStrategy() {
        return pricingStrategy;
    }

    /**
     * Calculates a ticket price using the active strategy.
     *
     * @param basePrice base movie ticket price
     * @param hallMultiplier theater hall price multiplier
     * @param seatTier selected seat category
     * @return the final ticket price
     * @throws IllegalArgumentException if any pricing input is invalid
     */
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

    /**
     * Calculates a ticket price using the selected showtime and seat.
     *
     * @param showtime the scheduled movie screening
     * @param seat the selected seat
     * @return the final ticket price
     * @throws NullPointerException if the showtime or seat is null
     */
    public double calculateShowtimeSeatPrice(
            Showtime showtime,
            Seat seat
    ) {
        Objects.requireNonNull(showtime, "Showtime cannot be null.");
        Objects.requireNonNull(seat, "Seat cannot be null.");

        double adjustedBasePrice =
                showtime.getMovie().getBasePrice()
                * (1.0 + showtime.getMovie().getGenreSurcharge());

        double hallMultiplier =
                showtime.getTheaterHall().getPriceMultiplier();

        return calculatePrice(
                adjustedBasePrice,
                hallMultiplier,
                seat.getTier()
        );
    }
}
