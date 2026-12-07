package com.cineverse.catalog;

import com.cineverse.model.movie.Movie;
import com.cineverse.model.movie.MovieFactory;
import com.cineverse.model.movie.MovieGenre;
import com.cineverse.model.theater.TheaterFactory;
import com.cineverse.model.theater.TheaterHall;
import com.cineverse.model.theater.TheaterType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies the catalog registry used by the movie, theater and showtime endpoints.
 */
class CatalogTest {

    private Catalog catalog;
    private Movie sciFi;
    private Movie comedy;
    private TheaterHall imax;

    @BeforeEach
    void setUp() {
        catalog = new Catalog();
        sciFi = catalog.addMovie(MovieFactory.createMovie(MovieGenre.SCI_FI, "MV-001", "Orbital Horizon", 141, null, 14.00));
        comedy = catalog.addMovie(MovieFactory.createMovie(MovieGenre.COMEDY, "MV-002", "Wedding Committee", 104, null, 10.00));
        imax = catalog.addTheater(TheaterFactory.createTheater(TheaterType.IMAX, "TH-01", "IMAX Dome", "Mall of Egypt"));
    }

    @Test
    @DisplayName("Movies are stored and looked up by identifier")
    void storesMovies() {
        assertEquals(2, catalog.getMovieCount());
        assertTrue(catalog.findMovie("MV-001").isPresent());
        assertEquals("Orbital Horizon", catalog.requireMovie("MV-001").getTitle());
        assertThrows(NoSuchElementException.class, () -> catalog.requireMovie("MV-999"));
    }

    @Test
    @DisplayName("A duplicated movie identifier is rejected")
    void rejectsDuplicateMovieId() {
        Movie duplicate = MovieFactory.createMovie(MovieGenre.DRAMA, "MV-001", "Letters from Alexandria", 122, null, 11.00);
        assertThrows(IllegalArgumentException.class, () -> catalog.addMovie(duplicate));
    }

    @Test
    @DisplayName("The catalog is filtered by genre and by title text")
    void filtersMovies() {
        List<Movie> sciFiMovies = catalog.listMovies(MovieGenre.SCI_FI, null);
        assertEquals(1, sciFiMovies.size());
        assertEquals("Orbital Horizon", sciFiMovies.get(0).getTitle());

        assertEquals(2, catalog.listMovies(null, null).size());
        assertEquals(1, catalog.listMovies(null, "wedding").size());
        assertEquals(0, catalog.listMovies(MovieGenre.ACTION, null).size());
    }

    @Test
    @DisplayName("Halls are stored and filtered by format")
    void storesTheaters() {
        assertEquals(1, catalog.getTheaterCount());
        assertEquals(imax, catalog.requireTheater("TH-01"));
        assertEquals(1, catalog.listTheaters(TheaterType.IMAX).size());
        assertEquals(0, catalog.listTheaters(TheaterType.VIP).size());
    }

    @Test
    @DisplayName("A scheduled showtime resolves the movie, the hall and the price")
    void schedulesShowtime() {
        ShowtimeSlot slot = catalog.scheduleShowtime("MV-001", "TH-01", "2026-12-08T19:30");

        assertEquals("ST-001", slot.id());
        assertEquals(1, catalog.getShowtimeCount());

        ShowtimeView view = catalog.listShowtimes(null, null).get(0);
        assertEquals("Orbital Horizon", view.movieTitle());
        assertEquals("IMAX Dome", view.theaterName());
        assertEquals("IMAX", view.theaterType());
        assertEquals(140, view.capacity());
        assertEquals(2026, java.time.LocalDateTime.parse(view.startsAt()).getYear());
        assertEquals(14.00 * 1.45 * 1.12, view.price(), 0.01);
    }

    @Test
    @DisplayName("Showtimes are filtered by movie and by hall")
    void filtersShowtimes() {
        catalog.scheduleShowtime("MV-001", "TH-01", "2026-12-08T19:30");
        catalog.scheduleShowtime("MV-002", "TH-01", "2026-12-08T21:30");

        assertEquals(2, catalog.listShowtimes(null, null).size());
        assertEquals(1, catalog.listShowtimes("MV-002", null).size());
        assertEquals(2, catalog.listShowtimes(null, "TH-01").size());
        assertEquals(0, catalog.listShowtimes("MV-002", "TH-09").size());
    }

    @Test
    @DisplayName("Scheduling rejects unknown references and malformed start times")
    void rejectsInvalidShowtime() {
        assertThrows(NoSuchElementException.class, () -> catalog.scheduleShowtime("MV-404", "TH-01", "2026-12-08T19:30"));
        assertThrows(NoSuchElementException.class, () -> catalog.scheduleShowtime("MV-001", "TH-404", "2026-12-08T19:30"));
        assertThrows(IllegalArgumentException.class, () -> catalog.scheduleShowtime("MV-001", "TH-01", "8 December 19:30"));
        assertThrows(IllegalArgumentException.class, () -> catalog.scheduleShowtime("MV-001", "TH-01", " "));
        assertEquals(0, catalog.getShowtimeCount());
    }

    @Test
    @DisplayName("Showtimes keep the order of their start time")
    void ordersShowtimesByStart() {
        catalog.scheduleShowtime("MV-002", "TH-01", "2026-12-09T21:30");
        catalog.scheduleShowtime("MV-001", "TH-01", "2026-12-08T19:30");

        List<ShowtimeView> showtimes = catalog.listShowtimes(null, null);
        assertEquals("ST-002", showtimes.get(0).id());
        assertEquals("ST-001", showtimes.get(1).id());
        assertEquals(sciFi.getTitle(), showtimes.get(0).movieTitle());
        assertEquals(comedy.getTitle(), showtimes.get(1).movieTitle());
    }
}
