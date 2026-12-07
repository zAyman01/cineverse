package com.cineverse.util;

import com.cineverse.catalog.Catalog;
import com.cineverse.model.movie.MovieFactory;
import com.cineverse.model.movie.MovieGenre;
import com.cineverse.model.theater.TheaterFactory;
import com.cineverse.model.theater.TheaterType;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Fills a {@link Catalog} with the demo lineup the catalog page opens with.
 *
 * <p>Every movie and hall is created through {@link MovieFactory} and {@link TheaterFactory},
 * so the seed data exercises the same creation path as the admin endpoints.
 */
public final class SeedDataLoader {

    private static final DateTimeFormatter SLOT_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private SeedDataLoader() {
    }

    /**
     * Builds a catalog whose showtimes start from today.
     *
     * @return a fully seeded catalog
     */
    public static Catalog load() {
        return load(LocalDate.now());
    }

    /**
     * Builds a catalog whose showtimes are placed relative to the given date.
     *
     * @param startDate date used as the first day of the schedule
     * @return a fully seeded catalog
     */
    public static Catalog load(LocalDate startDate) {
        if (startDate == null) {
            throw new IllegalArgumentException("Seed start date is required");
        }
        Catalog catalog = new Catalog();
        seedMovies(catalog);
        seedTheaters(catalog);
        seedShowtimes(catalog, startDate);
        return catalog;
    }

    private static void seedMovies(Catalog catalog) {
        catalog.addMovie(MovieFactory.createMovie(MovieGenre.ACTION, "MV-001", "Neon Pursuit", 128, "PG-13", 130.00));
        catalog.addMovie(MovieFactory.createMovie(MovieGenre.ACTION, "MV-002", "The Last Convoy", 116, null, 120.00));
        catalog.addMovie(MovieFactory.createMovie(MovieGenre.COMEDY, "MV-003", "Wedding Committee", 104, null, 95.00));
        catalog.addMovie(MovieFactory.createMovie(MovieGenre.DRAMA, "MV-004", "Letters from Alexandria", 122, "PG-13", 110.00));
        catalog.addMovie(MovieFactory.createMovie(MovieGenre.SCI_FI, "MV-005", "Orbital Horizon", 141, null, 150.00));
        catalog.addMovie(MovieFactory.createMovie(MovieGenre.SCI_FI, "MV-006", "Quiet Machines", 118, "PG-13", 140.00));
        catalog.addMovie(MovieFactory.createMovie(MovieGenre.ANIMATION, "MV-007", "Sky Pirates", 96, null, 75.00));
        catalog.addMovie(MovieFactory.createMovie(MovieGenre.ANIMATION, "MV-008", "The Little Lantern", 88, null, 60.00));
    }

    private static void seedTheaters(Catalog catalog) {
        catalog.addTheater(TheaterFactory.createTheater(TheaterType.STANDARD, "TH-01", "Hall 1", "Mall of Egypt"));
        catalog.addTheater(TheaterFactory.createTheater(TheaterType.IMAX, "TH-02", "IMAX Dome", "Mall of Egypt"));
        catalog.addTheater(TheaterFactory.createTheater(TheaterType.VIP, "TH-03", "Royal Lounge", "Downtown Cairo"));
        catalog.addTheater(TheaterFactory.createTheater(TheaterType.FOUR_DX, "TH-04", "4DX Arena", "City Stars"));
    }

    private static void seedShowtimes(Catalog catalog, LocalDate startDate) {
        catalog.scheduleShowtime("MV-001", "TH-02", slot(startDate.plusDays(1), "14:30"));
        catalog.scheduleShowtime("MV-003", "TH-01", slot(startDate.plusDays(1), "18:00"));
        catalog.scheduleShowtime("MV-005", "TH-02", slot(startDate.plusDays(1), "21:15"));
        catalog.scheduleShowtime("MV-007", "TH-01", slot(startDate.plusDays(2), "13:00"));
        catalog.scheduleShowtime("MV-004", "TH-03", slot(startDate.plusDays(2), "17:45"));
        catalog.scheduleShowtime("MV-006", "TH-04", slot(startDate.plusDays(2), "20:30"));
        catalog.scheduleShowtime("MV-002", "TH-01", slot(startDate.plusDays(3), "19:00"));
        catalog.scheduleShowtime("MV-008", "TH-03", slot(startDate.plusDays(3), "22:00"));
    }

    private static String slot(LocalDate date, String time) {
        return date.atTime(Integer.parseInt(time.substring(0, 2)), Integer.parseInt(time.substring(3))).format(SLOT_FORMAT);
    }
}
