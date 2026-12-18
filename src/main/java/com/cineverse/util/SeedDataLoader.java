package com.cineverse.util;

import com.cineverse.catalog.Catalog;
import com.cineverse.model.movie.MovieFactory;
import com.cineverse.model.movie.MovieGenre;
import com.cineverse.model.theater.TheaterFactory;
import com.cineverse.model.theater.TheaterType;

import java.time.LocalDate;

/**
 * Creates the demo catalog the application starts with. Movies and halls come from
 * {@link MovieFactory} and {@link TheaterFactory}, exactly like the ones added in the admin panel.
 */
public final class SeedDataLoader {

    private SeedDataLoader() {
    }

    /**
     * Creates the demo catalog with showtimes starting tomorrow.
     *
     * @return the filled catalog
     */
    public static Catalog load() {
        return load(LocalDate.now());
    }

    /**
     * Creates the demo catalog with showtimes in the three days after a date.
     *
     * @param today date the schedule is based on
     * @return the filled catalog
     * @throws IllegalArgumentException if the date is {@code null}
     */
    public static Catalog load(LocalDate today) {
        Validate.requirePresent(today, "Start date");
        Catalog catalog = new Catalog();
        addMovies(catalog);
        addTheaters(catalog);
        addShowtimes(catalog, today);
        return catalog;
    }

    private static void addMovies(Catalog catalog) {
        // A null age rating means the default rating of the genre.
        addMovie(catalog, MovieGenre.ACTION, "MV-001", "Neon Pursuit", 128, "PG-13", 130.00);
        addMovie(catalog, MovieGenre.ACTION, "MV-002", "The Last Convoy", 116, null, 120.00);
        addMovie(catalog, MovieGenre.COMEDY, "MV-003", "Wedding Committee", 104, null, 95.00);
        addMovie(catalog, MovieGenre.DRAMA, "MV-004", "Letters from Alexandria", 122, "PG-13", 110.00);
        addMovie(catalog, MovieGenre.SCI_FI, "MV-005", "Orbital Horizon", 141, null, 150.00);
        addMovie(catalog, MovieGenre.SCI_FI, "MV-006", "Quiet Machines", 118, "PG-13", 140.00);
        addMovie(catalog, MovieGenre.ANIMATION, "MV-007", "Sky Pirates", 96, null, 75.00);
        addMovie(catalog, MovieGenre.ANIMATION, "MV-008", "The Little Lantern", 88, null, 60.00);
    }

    private static void addTheaters(Catalog catalog) {
        addTheater(catalog, TheaterType.STANDARD, "TH-01", "Hall 1", "Mall of Egypt");
        addTheater(catalog, TheaterType.IMAX, "TH-02", "IMAX Dome", "Mall of Egypt");
        addTheater(catalog, TheaterType.VIP, "TH-03", "Royal Lounge", "Downtown Cairo");
        addTheater(catalog, TheaterType.FOUR_DX, "TH-04", "4DX Arena", "City Stars");
    }

    private static void addShowtimes(Catalog catalog, LocalDate today) {
        LocalDate firstDay = today.plusDays(1);
        catalog.scheduleShowtime("MV-001", "TH-02", firstDay + "T14:30");
        catalog.scheduleShowtime("MV-003", "TH-01", firstDay + "T18:00");
        catalog.scheduleShowtime("MV-005", "TH-02", firstDay + "T21:15");
        LocalDate secondDay = today.plusDays(2);
        catalog.scheduleShowtime("MV-007", "TH-01", secondDay + "T13:00");
        catalog.scheduleShowtime("MV-004", "TH-03", secondDay + "T17:45");
        catalog.scheduleShowtime("MV-006", "TH-04", secondDay + "T20:30");
        LocalDate thirdDay = today.plusDays(3);
        catalog.scheduleShowtime("MV-002", "TH-01", thirdDay + "T19:00");
        catalog.scheduleShowtime("MV-008", "TH-03", thirdDay + "T22:00");
    }

    private static void addMovie(Catalog catalog, MovieGenre genre, String id, String title,
                                 int durationMinutes, String ageRating, double basePrice) {
        catalog.addMovie(MovieFactory.createMovie(genre, id, title, durationMinutes, ageRating, basePrice));
    }

    private static void addTheater(Catalog catalog, TheaterType type, String id, String name, String location) {
        catalog.addTheater(TheaterFactory.createTheater(type, id, name, location));
    }
}
