package com.cineverse.model;

import com.cineverse.model.movie.Movie;
import com.cineverse.model.theater.TheaterHall;
import com.cineverse.model.theater.TheaterType;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;

/**
 * Scheduled movie screening linking a {@link Movie}, a {@link TheaterHall}, a start time,
 * and the live {@link Seat} grid for that hall.
 */
public class Showtime {

    private final String id;
    private final Movie movie;
    private final TheaterHall theaterHall;
    private final LocalDateTime startsAt;
    private final Map<String, Seat> seats;

    /**
     * Creates a showtime using the system UTC clock for seat hold expiration checks.
     *
     * @param id          unique showtime identifier (e.g., {@code "ST-001"}), must not be blank
     * @param movie       scheduled movie, must not be {@code null}
     * @param theaterHall hosting theater hall, must not be {@code null}
     * @param startsAt    screening start date-time, must not be {@code null}
     */
    public Showtime(String id, Movie movie, TheaterHall theaterHall, LocalDateTime startsAt) {
        this(id, movie, theaterHall, startsAt, Clock.systemUTC());
    }

    /**
     * Creates a showtime using an explicit {@link Clock} for all generated {@link Seat} instances.
     *
     * @param id          unique showtime identifier, must not be blank
     * @param movie       scheduled movie, must not be {@code null}
     * @param theaterHall hosting theater hall, must not be {@code null}
     * @param startsAt    screening start date-time, must not be {@code null}
     * @param clock       clock passed to each generated {@link Seat}, must not be {@code null}
     */
    public Showtime(String id, Movie movie, TheaterHall theaterHall, LocalDateTime startsAt, Clock clock) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Showtime ID is required");
        }
        this.id = id.trim();
        this.movie = Objects.requireNonNull(movie, "Movie is required");
        this.theaterHall = Objects.requireNonNull(theaterHall, "Theater hall is required");
        this.startsAt = Objects.requireNonNull(startsAt, "Start time is required");
        Objects.requireNonNull(clock, "Clock is required");
        this.seats = buildSeatMap(theaterHall, clock);
    }

    private static Map<String, Seat> buildSeatMap(TheaterHall hall, Clock clock) {
        int rows = hall.getRowCount();
        int cols = hall.getSeatsPerRow();
        Map<String, Seat> map = new LinkedHashMap<>(rows * cols);
        for (int r = 0; r < rows; r++) {
            String rowLabel = Character.toString((char) ('A' + r));
            for (int c = 1; c <= cols; c++) {
                String seatId = rowLabel + c;
                SeatTier tier = resolveTier(hall.getTheaterType(), r, rows, c);
                map.put(seatId, new Seat(seatId, rowLabel, c, tier, clock));
            }
        }
        return Collections.unmodifiableMap(map);
    }

    private static SeatTier resolveTier(TheaterType type, int rowIndex, int totalRows, int colNumber) {
        if (rowIndex == 0 && colNumber <= 2) {
            return SeatTier.ACCESSIBLE;
        }
        if (type == TheaterType.VIP) {
            return SeatTier.VIP_RECLINER;
        }
        if (rowIndex == totalRows - 1) {
            return SeatTier.COUPLE;
        }
        if (rowIndex == totalRows - 2) {
            return SeatTier.VIP_RECLINER;
        }
        return SeatTier.STANDARD;
    }

    /**
     * Returns the unique showtime identifier.
     *
     * @return showtime ID
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the scheduled movie.
     *
     * @return movie entity
     */
    public Movie getMovie() {
        return movie;
    }

    /**
     * Returns the hosting theater hall.
     *
     * @return theater hall entity
     */
    public TheaterHall getTheaterHall() {
        return theaterHall;
    }

    /**
     * Returns the screening start date and time.
     *
     * @return start date-time
     */
    public LocalDateTime getStartsAt() {
        return startsAt;
    }

    /**
     * Returns an unmodifiable view of all seats keyed by seat ID in row-major order.
     *
     * @return seat map
     */
    public Map<String, Seat> getSeats() {
        return seats;
    }

    /**
     * Returns all seats in row-major order.
     *
     * @return collection of seats
     */
    public Collection<Seat> getSeatList() {
        return seats.values();
    }

    /**
     * Looks up a seat by its label (e.g., {@code "C5"}), case-insensitively.
     *
     * @param seatId seat identifier
     * @return matching seat if present
     */
    public Optional<Seat> findSeat(String seatId) {
        if (seatId == null || seatId.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(seats.get(seatId.trim().toUpperCase()));
    }

    /**
     * Returns a seat by its label or throws {@link NoSuchElementException} if absent.
     *
     * @param seatId seat identifier
     * @return matching seat
     * @throws NoSuchElementException if no seat matches {@code seatId}
     */
    public Seat requireSeat(String seatId) {
        return findSeat(seatId)
                .orElseThrow(() -> new NoSuchElementException("Unknown seat '" + seatId + "' in showtime " + id));
    }

    /**
     * Computes the showtime's base ticket price combining movie base price, hall multiplier,
     * and genre surcharge, rounded to two decimal places.
     *
     * @return base ticket price for a standard seat
     */
    public double getBaseTicketPrice() {
        double raw = movie.getBasePrice()
                * theaterHall.getPriceMultiplier()
                * (1.0 + movie.getGenreSurcharge());
        return Math.round(raw * 100.0) / 100.0;
    }

    /**
     * Counts seats currently in the {@code AVAILABLE} state (cleaning up expired holds first).
     *
     * @return available seat count
     */
    public int getAvailableSeatCount() {
        int available = 0;
        for (Seat seat : seats.values()) {
            if ("AVAILABLE".equals(seat.getStateName())) {
                available++;
            }
        }
        return available;
    }
}
