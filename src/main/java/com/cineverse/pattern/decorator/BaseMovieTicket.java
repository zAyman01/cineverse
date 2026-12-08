package com.cineverse.pattern.decorator;

/**
 * Concrete Component in the Decorator Pattern.
 * Represents the basic movie ticket before any add-ons are applied.
 */
public class BaseMovieTicket implements TicketComponent {

    private final String movieName;
    private final String seatNumber;
    private final double basePrice;

    public BaseMovieTicket(String movieName, String seatNumber, double basePrice) {
        this.movieName = movieName;
        this.seatNumber = seatNumber;
        this.basePrice = basePrice;
    }

    @Override
    public String getDescription() {
        return "Movie: " + movieName + ", Seat: " + seatNumber;
    }

    @Override
    public double getPrice() {
        return basePrice;
    }

    public String getMovieName() {
        return movieName;
    }

    public String getSeatNumber() {
        return seatNumber;
    }
}
