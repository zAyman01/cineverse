
package com.cineverse.service;

import com.cineverse.model.SeatTier;
import com.cineverse.pattern.strategy.PricingStrategy;

import com.cineverse.model.Seat;
import com.cineverse.model.Showtime;

import java.util.Objects;


public class PricingService {

    private PricingStrategy pricingStrategy;

    public PricingService(PricingStrategy pricingStrategy) {
        setPricingStrategy(pricingStrategy);
    }

 
    public void setPricingStrategy(PricingStrategy pricingStrategy) {
        this.pricingStrategy = Objects.requireNonNull(
                pricingStrategy,
                "Pricing strategy cannot be null."
        );
    }


    public PricingStrategy getPricingStrategy() {
        return pricingStrategy;
    }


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
