package com.cineverse.util;

import com.cineverse.catalog.Catalog;
import com.cineverse.model.movie.Movie;
import com.cineverse.model.movie.MovieDetails;
import com.cineverse.model.movie.MovieFactory;
import com.cineverse.model.movie.MovieGenre;
import com.cineverse.model.theater.TheaterFactory;
import com.cineverse.model.theater.TheaterHall;
import com.cineverse.model.theater.TheaterType;

import java.time.LocalDate;
import java.util.List;

/**
 * Creates the catalog the application starts with. Movies and halls come from
 * {@link MovieFactory} and {@link TheaterFactory}, exactly like the ones added in the admin panel.
 */
public final class SeedDataLoader {

    private static final double BASE_PRICE = 120.00;
    private static final int SCHEDULED_DAYS = 3;
    private static final int SHOWTIMES_PER_MOVIE = 2;

    /** Four hours apart, so a long movie ends before the next one starts. */
    private static final List<String> START_TIMES = List.of("13:30", "17:30", "21:30");

    /** Shown when the current movies cannot be downloaded. */
    private static final List<MovieDetails> BUILT_IN_MOVIES = List.of(
            new MovieDetails(MovieGenre.ACTION, "Top Gun: Maverick", 130, "PG-13"),
            new MovieDetails(MovieGenre.ACTION, "Mad Max: Fury Road", 120, "R"),
            new MovieDetails(MovieGenre.COMEDY, "Groundhog Day", 101, "PG"),
            new MovieDetails(MovieGenre.DRAMA, "The Shawshank Redemption", 142, "R"),
            new MovieDetails(MovieGenre.SCI_FI, "Interstellar", 169, "PG-13"),
            new MovieDetails(MovieGenre.SCI_FI, "Dune: Part Two", 166, "PG-13"),
            new MovieDetails(MovieGenre.ANIMATION, "Toy Story", 81, "G"),
            new MovieDetails(MovieGenre.ANIMATION, "Finding Nemo", 100, "G"));

    private SeedDataLoader() {
    }

    /**
     * Creates the catalog with the built-in movies and showtimes starting tomorrow.
     *
     * @return the filled catalog
     */
    public static Catalog load() {
        return load(LocalDate.now());
    }

    /**
     * Creates the catalog with the built-in movies and showtimes in the three days after a date.
     *
     * @param today date the schedule is based on
     * @return the filled catalog
     * @throws IllegalArgumentException if the date is {@code null}
     */
    public static Catalog load(LocalDate today) {
        Validate.requirePresent(today, "Start date");
        Catalog catalog = new Catalog();
        addTheater(catalog, TheaterType.STANDARD, "TH-01", "Hall 1", "Mall of Egypt");
        addTheater(catalog, TheaterType.IMAX, "TH-02", "IMAX Dome", "Mall of Egypt");
        addTheater(catalog, TheaterType.VIP, "TH-03", "Royal Lounge", "Downtown Cairo");
        addTheater(catalog, TheaterType.FOUR_DX, "TH-04", "4DX Arena", "City Stars");
        addMovies(catalog, BUILT_IN_MOVIES, today);
        return catalog;
    }

    /**
     * Replaces the movies and showtimes of a catalog. Must run before the first booking.
     *
     * @param catalog catalog to change
     * @param movies  movies to show, at least one
     * @param today   date the schedule is based on
     */
    public static void replaceMovies(Catalog catalog, List<MovieDetails> movies, LocalDate today) {
        catalog.clearMovies();
        addMovies(catalog, movies, today);
    }

    private static void addMovies(Catalog catalog, List<MovieDetails> movies, LocalDate today) {
        List<Movie> added = movies.stream()
                .map(details -> catalog.addMovie(
                        MovieFactory.createMovie(catalog.nextMovieId(), details, BASE_PRICE)))
                .toList();
        addShowtimes(catalog, added, today);
    }

    /** Spreads the showtimes over the days, halls and start times. No hall is used twice at the same time. */
    private static void addShowtimes(Catalog catalog, List<Movie> movies, LocalDate today) {
        List<TheaterHall> halls = catalog.listTheaters(null);
        int hallDays = halls.size() * SCHEDULED_DAYS;
        int capacity = hallDays * START_TIMES.size();
        int showtimeCount = Math.min(movies.size() * SHOWTIMES_PER_MOVIE, capacity);
        for (int i = 0; i < showtimeCount; i++) {
            Movie movie = movies.get(i % movies.size());
            TheaterHall hall = halls.get(i % halls.size());
            LocalDate day = today.plusDays(1 + i % SCHEDULED_DAYS);
            // The same hall and day return after hallDays rounds, and then get the next start time.
            String startTime = START_TIMES.get((i / hallDays + i % hallDays / halls.size()) % START_TIMES.size());
            catalog.scheduleShowtime(movie.getId(), hall.getId(), day + "T" + startTime);
        }
    }

    private static void addTheater(Catalog catalog, TheaterType type, String id, String name, String location) {
        catalog.addTheater(TheaterFactory.createTheater(type, id, name, location));
    }
}
