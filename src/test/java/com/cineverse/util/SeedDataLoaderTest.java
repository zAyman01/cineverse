package com.cineverse.util;

import com.cineverse.catalog.Catalog;
import com.cineverse.model.Showtime;
import com.cineverse.model.movie.Movie;
import com.cineverse.model.movie.MovieDetails;
import com.cineverse.model.movie.MovieGenre;
import com.cineverse.model.theater.TheaterHall;
import com.cineverse.model.theater.TheaterType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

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
        assertEquals(16, catalog.getShowtimeCount());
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
    @DisplayName("No hall shows two movies at the same time, even when the schedule is full")
    void neverUsesHallTwice() {
        Catalog catalog = SeedDataLoader.load(LocalDate.of(2026, 12, 8));
        List<MovieDetails> movies = IntStream.rangeClosed(1, 30)
                .mapToObj(number -> new MovieDetails(MovieGenre.DRAMA, "Movie " + number, 100, null))
                .toList();
        SeedDataLoader.replaceMovies(catalog, movies, LocalDate.of(2026, 12, 8));

        List<Showtime> showtimes = catalog.listShowtimes(null, null);
        Set<String> usedHalls = new HashSet<>();
        for (Showtime showtime : showtimes) {
            assertTrue(usedHalls.add(showtime.getTheaterHall().getId() + " " + showtime.getStartsAt()));
        }
        assertEquals(30, catalog.getMovieCount());
        assertEquals(36, showtimes.size());
    }

    @Test
    @DisplayName("Seeded showtimes start after the requested date")
    void seedsShowtimesFromStartDate() {
        LocalDate startDate = LocalDate.of(2026, 12, 8);
        Catalog catalog = SeedDataLoader.load(startDate);

        List<Showtime> showtimes = catalog.listShowtimes(null, null);
        for (Showtime showtime : showtimes) {
            assertTrue(showtime.getStartsAt().toLocalDate().isAfter(startDate));
            assertTrue(showtime.getBaseTicketPrice() > 0);
        }
    }
}
