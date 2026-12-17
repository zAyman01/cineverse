package com.cineverse.pattern.decorator;

import com.cineverse.util.Validate;

/**
 * Concrete ticket component representing a single movie seat before add-ons.
 */
// [Pattern: Decorator - ConcreteComponent] Base movie ticket wrapped by optional add-on decorators.
public class BaseMovieTicket implements TicketComponent {

    private final String movieName;
    private final String seatNumber;
    private final double basePrice;

    /**
     * Creates a base movie ticket.
     *
     * @param movieName  title of the movie, must not be blank
     * @param seatNumber seat label (e.g. {@code "C5"}), must not be blank
     * @param basePrice  base ticket price, must be finite and non-negative
     * @throws IllegalArgumentException if any argument is invalid
     */
    public BaseMovieTicket(String movieName, String seatNumber, double basePrice) {
        this.movieName = Validate.requireText(movieName, "Movie name");
        this.seatNumber = Validate.requireText(seatNumber, "Seat number");
        this.basePrice = Validate.requireNonNegative(basePrice, "Base price");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDescription() {
        return "Movie: " + movieName + ", Seat: " + seatNumber;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double getPrice() {
        return basePrice;
    }

    /**
     * Returns the movie title on this ticket.
     *
     * @return movie title
     */
    public String getMovieName() {
        return movieName;
    }

    /**
     * Returns the seat label on this ticket.
     *
     * @return seat label
     */
    public String getSeatNumber() {
        return seatNumber;
    }
}
