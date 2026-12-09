package com.cineverse.catalog;

import com.cineverse.model.movie.Movie;
import com.cineverse.model.movie.MovieGenre;
import com.cineverse.model.theater.TheaterHall;
import com.cineverse.model.theater.TheaterType;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * In-memory registry of the movies, halls and showtimes shown in the catalog.
 *
 * <p>The catalog is shared by the REST handlers, so every collection is thread safe and is
 * returned as an immutable copy. It holds catalog data only: seat locking, sessions and
 * bookings belong to the booking engine.
 */
public class Catalog {

    private final Map<String, Movie> movies = new ConcurrentSkipListMap<>();
    private final Map<String, TheaterHall> theaters = new ConcurrentSkipListMap<>();
    private final Map<String, ShowtimeSlot> showtimes = new ConcurrentSkipListMap<>();
    private final AtomicInteger movieSequence = new AtomicInteger();
    private final AtomicInteger theaterSequence = new AtomicInteger();
    private final AtomicInteger showtimeSequence = new AtomicInteger();

    /**
     * Registers a movie in the catalog.
     *
     * @param movie movie to register
     * @return the registered movie
     * @throws IllegalArgumentException if the movie is {@code null} or its identifier is already taken
     */
    public Movie addMovie(Movie movie) {
        if (movie == null) {
            throw new IllegalArgumentException("Movie is required");
        }
        Movie existing = movies.putIfAbsent(movie.getId(), movie);
        if (existing != null) {
            throw new IllegalArgumentException("Movie id already exists: " + movie.getId());
        }
        return movie;
    }

    /**
     * Looks a movie up by identifier.
     *
     * @param id movie identifier
     * @return the movie when it is registered
     */
    public Optional<Movie> findMovie(String id) {
        return id == null ? Optional.empty() : Optional.ofNullable(movies.get(id.trim()));
    }

    /**
     * Returns a movie by identifier.
     *
     * @param id movie identifier
     * @return the registered movie
     * @throws NoSuchElementException if no movie uses that identifier
     */
    public Movie requireMovie(String id) {
        return findMovie(id).orElseThrow(() -> new NoSuchElementException("Unknown movie: " + id));
    }

    /**
     * Lists movies, optionally narrowed by genre and title text.
     *
     * @param genre genre to keep, or {@code null} for every genre
     * @param query text that must appear in the title, or {@code null}/blank for every title
     * @return matching movies ordered by title
     */
    public List<Movie> listMovies(MovieGenre genre, String query) {
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Movie> result = new ArrayList<>();
        for (Movie movie : movies.values()) {
            if (genre != null && movie.getGenre() != genre) {
                continue;
            }
            if (!needle.isEmpty() && !movie.getTitle().toLowerCase(Locale.ROOT).contains(needle)) {
                continue;
            }
            result.add(movie);
        }
        result.sort(Comparator.comparing(Movie::getTitle, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Movie::getId));
        return List.copyOf(result);
    }

    /**
     * Registers a hall in the catalog.
     *
     * @param hall hall to register
     * @return the registered hall
     * @throws IllegalArgumentException if the hall is {@code null} or its identifier is already taken
     */
    public TheaterHall addTheater(TheaterHall hall) {
        if (hall == null) {
            throw new IllegalArgumentException("Theater is required");
        }
        TheaterHall existing = theaters.putIfAbsent(hall.getId(), hall);
        if (existing != null) {
            throw new IllegalArgumentException("Theater id already exists: " + hall.getId());
        }
        return hall;
    }

    /**
     * Looks a hall up by identifier.
     *
     * @param id hall identifier
     * @return the hall when it is registered
     */
    public Optional<TheaterHall> findTheater(String id) {
        return id == null ? Optional.empty() : Optional.ofNullable(theaters.get(id.trim()));
    }

    /**
     * Returns a hall by identifier.
     *
     * @param id hall identifier
     * @return the registered hall
     * @throws NoSuchElementException if no hall uses that identifier
     */
    public TheaterHall requireTheater(String id) {
        return findTheater(id).orElseThrow(() -> new NoSuchElementException("Unknown theater: " + id));
    }

    /**
     * Lists halls, optionally narrowed by format.
     *
     * @param type format to keep, or {@code null} for every format
     * @return matching halls ordered by name
     */
    public List<TheaterHall> listTheaters(TheaterType type) {
        List<TheaterHall> result = new ArrayList<>();
        for (TheaterHall hall : theaters.values()) {
            if (type == null || hall.getTheaterType() == type) {
                result.add(hall);
            }
        }
        result.sort(Comparator.comparing(TheaterHall::getName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(TheaterHall::getId));
        return List.copyOf(result);
    }

    /**
     * Schedules a movie in a hall at a start time.
     *
     * @param movieId   identifier of a registered movie
     * @param theaterId identifier of a registered hall
     * @param startsAt  start time in ISO local date-time form, for example {@code "2026-12-08T19:30"}
     * @return the created slot
     * @throws NoSuchElementException   if the movie or the hall is unknown
     * @throws IllegalArgumentException if the start time is missing or is not a valid date-time
     */
    public ShowtimeSlot scheduleShowtime(String movieId, String theaterId, String startsAt) {
        Movie movie = requireMovie(movieId);
        TheaterHall hall = requireTheater(theaterId);
        if (startsAt == null || startsAt.isBlank()) {
            throw new IllegalArgumentException("Showtime start time is required");
        }
        String normalized;
        try {
            normalized = LocalDateTime.parse(startsAt.trim()).toString();
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Start time must use the yyyy-MM-ddTHH:mm format, got: " + startsAt);
        }
        String id = "ST-" + String.format("%03d", showtimeSequence.incrementAndGet());
        ShowtimeSlot slot = new ShowtimeSlot(id, movie.getId(), hall.getId(), normalized);
        showtimes.put(id, slot);
        return slot;
    }

    /**
     * Lists showtimes with the movie and hall details resolved.
     *
     * @param movieId   keep only showtimes of this movie, or {@code null} for every movie
     * @param theaterId keep only showtimes in this hall, or {@code null} for every hall
     * @return matching showtimes ordered by start time
     */
    public List<ShowtimeView> listShowtimes(String movieId, String theaterId) {
        List<ShowtimeView> result = new ArrayList<>();
        for (ShowtimeSlot slot : showtimes.values()) {
            if (movieId != null && !movieId.isBlank() && !slot.movieId().equals(movieId.trim())) {
                continue;
            }
            if (theaterId != null && !theaterId.isBlank() && !slot.theaterId().equals(theaterId.trim())) {
                continue;
            }
            Movie movie = movies.get(slot.movieId());
            TheaterHall hall = theaters.get(slot.theaterId());
            if (movie == null || hall == null) {
                continue;
            }
            result.add(toView(slot, movie, hall));
        }
        result.sort(Comparator.comparing(ShowtimeView::startsAt).thenComparing(ShowtimeView::id));
        return List.copyOf(result);
    }

    /**
     * Returns a showtime with the movie and hall details resolved.
     *
     * @param id showtime identifier
     * @return the showtime when it is scheduled
     */
    public Optional<ShowtimeView> findShowtime(String id) {
        if (id == null) {
            return Optional.empty();
        }
        ShowtimeSlot slot = showtimes.get(id.trim());
        if (slot == null) {
            return Optional.empty();
        }
        Movie movie = movies.get(slot.movieId());
        TheaterHall hall = theaters.get(slot.theaterId());
        if (movie == null || hall == null) {
            return Optional.empty();
        }
        return Optional.of(toView(slot, movie, hall));
    }

    /**
     * Generates the next unique movie identifier in {@code MV-NNN} form.
     *
     * @return unused movie identifier
     */
    public String nextMovieId() {
        String candidate;
        do {
            candidate = String.format("MV-%03d", movieSequence.incrementAndGet());
        } while (movies.containsKey(candidate));
        return candidate;
    }

    /**
     * Generates the next unique theater identifier in {@code TH-NN} form.
     *
     * @return unused theater identifier
     */
    public String nextTheaterId() {
        String candidate;
        do {
            candidate = String.format("TH-%02d", theaterSequence.incrementAndGet());
        } while (theaters.containsKey(candidate));
        return candidate;
    }

    /**
     * Returns the number of registered movies.
     *
     * @return movie count
     */
    public int getMovieCount() {
        return movies.size();
    }

    /**
     * Returns the number of registered halls.
     *
     * @return hall count
     */
    public int getTheaterCount() {
        return theaters.size();
    }

    /**
     * Returns the number of scheduled showtimes.
     *
     * @return showtime count
     */
    public int getShowtimeCount() {
        return showtimes.size();
    }

    private ShowtimeView toView(ShowtimeSlot slot, Movie movie, TheaterHall hall) {
        return new ShowtimeView(
                slot.id(),
                movie.getId(),
                movie.getTitle(),
                movie.getGenre().name(),
                movie.getGenreLabel(),
                movie.getDurationMinutes(),
                hall.getId(),
                hall.getName(),
                hall.getTheaterType().name(),
                hall.getTypeLabel(),
                hall.getLocation(),
                slot.startsAt(),
                hall.getCapacity(),
                baseTicketPrice(movie, hall));
    }

    private double baseTicketPrice(Movie movie, TheaterHall hall) {
        double raw = movie.getBasePrice() * hall.getPriceMultiplier() * (1 + movie.getGenreSurcharge());
        return Math.round(raw * 100.0) / 100.0;
    }
}
