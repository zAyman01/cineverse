package com.cineverse.pattern.decorator;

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
        if (movieName == null || movieName.isBlank()) {
            throw new IllegalArgumentException("Movie name is required");
        }
        if (seatNumber == null || seatNumber.isBlank()) {
            throw new IllegalArgumentException("Seat number is required");
        }
        if (!Double.isFinite(basePrice) || basePrice < 0) {
            throw new IllegalArgumentException("Base price must be a finite non-negative number, got: " + basePrice);
        }
        this.movieName = movieName.trim();
        this.seatNumber = seatNumber.trim();
        this.basePrice = basePrice;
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
