package com.cineverse.util;

import com.cineverse.catalog.Catalog;
import com.cineverse.catalog.ShowtimeView;
import com.cineverse.model.movie.Movie;
import com.cineverse.model.movie.MovieGenre;
import com.cineverse.model.theater.TheaterHall;
import com.cineverse.model.theater.TheaterType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies the demo lineup created by {@link SeedDataLoader}.
 */
class SeedDataLoaderTest {

    @Test
    @DisplayName("The seed data fills the catalog with movies, halls and showtimes")
    void loadsFullCatalog() {
        Catalog catalog = SeedDataLoader.load(LocalDate.of(2026, 12, 8));

        assertEquals(8, catalog.getMovieCount());
        assertEquals(4, catalog.getTheaterCount());
        assertEquals(8, catalog.getShowtimeCount());
    }

    @Test
    @DisplayName("Every genre and every hall format appears in the seed data")
    void coversAllGenresAndFormats() {
        Catalog catalog = SeedDataLoader.load(LocalDate.of(2026, 12, 8));

        Set<MovieGenre> genres = EnumSet.noneOf(MovieGenre.class);
        for (Movie movie : catalog.listMovies(null, null)) {
            genres.add(movie.getGenre());
        }

        Set<TheaterType> formats = EnumSet.noneOf(TheaterType.class);
        for (TheaterHall hall : catalog.listTheaters(null)) {
            formats.add(hall.getTheaterType());
        }

        assertEquals(EnumSet.allOf(MovieGenre.class), genres);
        assertEquals(EnumSet.allOf(TheaterType.class), formats);
    }

    @Test
    @DisplayName("Seeded showtimes start on or after the requested date")
    void seedsShowtimesFromStartDate() {
        LocalDate startDate = LocalDate.of(2026, 12, 8);
        Catalog catalog = SeedDataLoader.load(startDate);

        List<ShowtimeView> showtimes = catalog.listShowtimes(null, null);
        for (ShowtimeView showtime : showtimes) {
            assertTrue(LocalDate.parse(showtime.startsAt().substring(0, 10)).isAfter(startDate.minusDays(1)));
            assertTrue(showtime.price() > 0);
        }
    }
}
