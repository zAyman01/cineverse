package com.cineverse.catalog;

import com.cineverse.model.Showtime;
import com.cineverse.model.movie.Movie;
import com.cineverse.model.movie.MovieGenre;
import com.cineverse.model.theater.TheaterHall;
import com.cineverse.model.theater.TheaterType;
import com.cineverse.util.Validate;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Stores the movies, halls and showtimes in memory. Several requests may use it at the same time,
 * so the maps are thread safe and every list it returns is a copy.
 */
public class Catalog {

    private final Map<String, Movie> movies = new ConcurrentSkipListMap<>();
    private final Map<String, TheaterHall> theaters = new ConcurrentSkipListMap<>();
    private final Map<String, Showtime> showtimes = new ConcurrentSkipListMap<>();
    private final AtomicInteger lastMovieNumber = new AtomicInteger();
    private final AtomicInteger lastTheaterNumber = new AtomicInteger();
    private final AtomicInteger lastShowtimeNumber = new AtomicInteger();

    // ---------- Movies ----------

    /**
     * Adds a movie.
     *
     * @param movie movie to add
     * @return the added movie
     * @throws IllegalArgumentException if the movie is missing or its identifier is already used
     */
    public Movie addMovie(Movie movie) {
        Validate.requirePresent(movie, "Movie");
        if (movies.putIfAbsent(movie.getId(), movie) != null) {
            throw new IllegalArgumentException("Movie id already exists: " + movie.getId());
        }
        return movie;
    }

    /**
     * Returns a movie by its identifier.
     *
     * @param movieId movie identifier
     * @return the movie
     * @throws IllegalArgumentException if the identifier is blank
     * @throws NoSuchElementException   if the movie does not exist
     */
    public Movie requireMovie(String movieId) {
        return require(movies, movieId, "movie");
    }

    /**
     * Lists movies ordered by title.
     *
     * @param genre     genre to keep, or {@code null} for every genre
     * @param titleText text the title must contain, or {@code null} for every title
     * @return matching movies
     */
    public List<Movie> listMovies(MovieGenre genre, String titleText) {
        String wanted = titleText == null ? "" : titleText.trim().toLowerCase(Locale.ROOT);
        return movies.values().stream()
                .filter(movie -> genre == null || movie.getGenre() == genre)
                .filter(movie -> movie.getTitle().toLowerCase(Locale.ROOT).contains(wanted))
                .sorted(Comparator.comparing(Movie::getTitle, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    /**
     * Returns an identifier no movie uses yet.
     *
     * @return identifier such as {@code "MV-009"}
     */
    public String nextMovieId() {
        return nextId("MV-%03d", lastMovieNumber, movies);
    }

    /**
     * Returns the number of movies.
     *
     * @return movie count
     */
    public int getMovieCount() {
        return movies.size();
    }

    // ---------- Halls ----------

    /**
     * Adds a hall.
     *
     * @param hall hall to add
     * @return the added hall
     * @throws IllegalArgumentException if the hall is missing or its identifier is already used
     */
    public TheaterHall addTheater(TheaterHall hall) {
        Validate.requirePresent(hall, "Theater");
        if (theaters.putIfAbsent(hall.getId(), hall) != null) {
            throw new IllegalArgumentException("Theater id already exists: " + hall.getId());
        }
        return hall;
    }

    /**
     * Returns a hall by its identifier.
     *
     * @param theaterId hall identifier
     * @return the hall
     * @throws IllegalArgumentException if the identifier is blank
     * @throws NoSuchElementException   if the hall does not exist
     */
    public TheaterHall requireTheater(String theaterId) {
        return require(theaters, theaterId, "theater");
    }

    /**
     * Lists halls ordered by name.
     *
     * @param type format to keep, or {@code null} for every format
     * @return matching halls
     */
    public List<TheaterHall> listTheaters(TheaterType type) {
        return theaters.values().stream()
                .filter(hall -> type == null || hall.getTheaterType() == type)
                .sorted(Comparator.comparing(TheaterHall::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    /**
     * Returns an identifier no hall uses yet.
     *
     * @return identifier such as {@code "TH-05"}
     */
    public String nextTheaterId() {
        return nextId("TH-%02d", lastTheaterNumber, theaters);
    }

    /**
     * Returns the number of halls.
     *
     * @return hall count
     */
    public int getTheaterCount() {
        return theaters.size();
    }

    // ---------- Showtimes ----------

    /**
     * Schedules a movie in a hall. The new showtime can be booked immediately.
     *
     * @param movieId   movie identifier
     * @param theaterId hall identifier
     * @param startsAt  start time, for example {@code "2026-12-08T19:30"}
     * @return the new showtime
     * @throws IllegalArgumentException if a value is blank or the start time is not a valid date-time
     * @throws NoSuchElementException   if the movie or hall does not exist
     */
    public Showtime scheduleShowtime(String movieId, String theaterId, String startsAt) {
        Movie movie = requireMovie(movieId);
        TheaterHall hall = requireTheater(theaterId);
        LocalDateTime start = parseStartTime(startsAt);
        Showtime showtime = new Showtime(nextId("ST-%03d", lastShowtimeNumber, showtimes), movie, hall, start);
        showtimes.put(showtime.getId(), showtime);
        return showtime;
    }

    /**
     * Returns a showtime by its identifier. Repeated calls return the same object.
     *
     * @param showtimeId showtime identifier
     * @return the showtime
     * @throws IllegalArgumentException if the identifier is blank
     * @throws NoSuchElementException   if the showtime does not exist
     */
    public Showtime requireShowtime(String showtimeId) {
        return require(showtimes, showtimeId, "showtime");
    }

    /**
     * Lists showtimes ordered by start time.
     *
     * @param movieId   movie to keep, or {@code null} or blank for every movie
     * @param theaterId hall to keep, or {@code null} or blank for every hall
     * @return matching showtimes
     */
    public List<Showtime> listShowtimes(String movieId, String theaterId) {
        return showtimes.values().stream()
                .filter(showtime -> matchesFilter(movieId, showtime.getMovie().getId()))
                .filter(showtime -> matchesFilter(theaterId, showtime.getTheaterHall().getId()))
                .sorted(Comparator.comparing(Showtime::getStartsAt).thenComparing(Showtime::getId))
                .toList();
    }

    /**
     * Returns the number of showtimes.
     *
     * @return showtime count
     */
    public int getShowtimeCount() {
        return showtimes.size();
    }

    /** Removes every movie and showtime and keeps the halls. Only used before the first booking. */
    public void clearMovies() {
        showtimes.clear();
        movies.clear();
        lastMovieNumber.set(0);
        lastShowtimeNumber.set(0);
    }

    // ---------- Helpers ----------

    private static <T> T require(Map<String, T> items, String id, String itemName) {
        T item = items.get(Validate.requireText(id, "The " + itemName + " id"));
        if (item == null) {
            throw new NoSuchElementException("Unknown " + itemName + ": " + id);
        }
        return item;
    }

    private static String nextId(String format, AtomicInteger lastNumber, Map<String, ?> usedIds) {
        String id;
        do {
            id = String.format(format, lastNumber.incrementAndGet());
        } while (usedIds.containsKey(id));
        return id;
    }

    private static boolean matchesFilter(String filter, String value) {
        return filter == null || filter.isBlank() || filter.trim().equals(value);
    }

    private static LocalDateTime parseStartTime(String startsAt) {
        try {
            return LocalDateTime.parse(Validate.requireText(startsAt, "Start time"));
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Start time must use the yyyy-MM-ddTHH:mm format, got: " + startsAt);
        }
    }
}
