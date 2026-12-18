package com.cineverse.model;

import com.cineverse.model.movie.Movie;
import com.cineverse.model.theater.TheaterHall;
import com.cineverse.model.theater.TheaterType;
import com.cineverse.util.Money;
import com.cineverse.util.Validate;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * One screening: a {@link Movie} in a {@link TheaterHall} at a start time, with its own seats.
 */
public class Showtime {

    private static final int ACCESSIBLE_SEATS = 2;

    private final String id;
    private final Movie movie;
    private final TheaterHall theaterHall;
    private final LocalDateTime startsAt;
    private final Map<String, Seat> seats;

    /**
     * Creates a showtime with every seat available.
     *
     * @param id          unique identifier, for example {@code "ST-001"}
     * @param movie       movie to show
     * @param theaterHall hall that shows it
     * @param startsAt    start date and time
     */
    public Showtime(String id, Movie movie, TheaterHall theaterHall, LocalDateTime startsAt) {
        this.id = Validate.requireText(id, "Showtime ID");
        this.movie = Objects.requireNonNull(movie, "Movie is required");
        this.theaterHall = Objects.requireNonNull(theaterHall, "Theater hall is required");
        this.startsAt = Objects.requireNonNull(startsAt, "Start time is required");
        this.seats = createSeats(theaterHall);
    }

    private static Map<String, Seat> createSeats(TheaterHall hall) {
        Map<String, Seat> seats = new LinkedHashMap<>();
        for (int rowIndex = 0; rowIndex < hall.getRowCount(); rowIndex++) {
            String rowLabel = TheaterHall.rowLabel(rowIndex);
            for (int seatNumber = 1; seatNumber <= hall.getSeatsPerRow(); seatNumber++) {
                String seatId = rowLabel + seatNumber;
                seats.put(seatId, new Seat(seatId, rowLabel, seatNumber, chooseTier(hall, rowIndex, seatNumber)));
            }
        }
        return Collections.unmodifiableMap(seats);
    }

    /**
     * The first two seats are accessible. A VIP hall has only recliners. Every other hall ends with a
     * row of recliners and a row of couple seats.
     */
    private static SeatTier chooseTier(TheaterHall hall, int rowIndex, int seatNumber) {
        int lastRow = hall.getRowCount() - 1;
        if (rowIndex == 0 && seatNumber <= ACCESSIBLE_SEATS) {
            return SeatTier.ACCESSIBLE;
        }
        if (hall.getTheaterType() == TheaterType.VIP || rowIndex == lastRow - 1) {
            return SeatTier.VIP_RECLINER;
        }
        return rowIndex == lastRow ? SeatTier.COUPLE : SeatTier.STANDARD;
    }

    /**
     * Returns a seat by its label, ignoring case.
     *
     * @param seatId seat label, for example {@code "C5"}
     * @return the seat
     * @throws IllegalArgumentException if the label is blank
     * @throws NoSuchElementException   if the hall has no such seat
     */
    public Seat requireSeat(String seatId) {
        Seat seat = seats.get(Validate.requireText(seatId, "Seat ID").toUpperCase(Locale.ROOT));
        if (seat == null) {
            throw new NoSuchElementException("Unknown seat '" + seatId + "' in showtime " + id);
        }
        return seat;
    }

    /**
     * Returns the price of a standard seat: movie price with surcharge x hall multiplier.
     *
     * @return price in EGP, rounded to two decimal places
     */
    public double getBaseTicketPrice() {
        return Money.round(movie.getPriceWithSurcharge() * theaterHall.getPriceMultiplier());
    }

    /**
     * Returns the number of seats nobody holds or booked.
     *
     * @return available seat count
     */
    public int getAvailableSeatCount() {
        return (int) seats.values().stream().filter(Seat::isAvailable).count();
    }

    /**
     * Returns every seat, row by row.
     *
     * @return read-only collection of seats
     */
    public Collection<Seat> getSeats() {
        return seats.values();
    }

    /**
     * Returns the showtime identifier.
     *
     * @return identifier such as {@code "ST-001"}
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the movie.
     *
     * @return movie that is shown
     */
    public Movie getMovie() {
        return movie;
    }

    /**
     * Returns the hall.
     *
     * @return hall that shows the movie
     */
    public TheaterHall getTheaterHall() {
        return theaterHall;
    }

    /**
     * Returns the start time.
     *
     * @return start date and time
     */
    public LocalDateTime getStartsAt() {
        return startsAt;
    }
}
