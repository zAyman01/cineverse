package com.cineverse.model.movie;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies that {@link MovieFactory} produces the right genre class and defaults.
 */
class MovieFactoryTest {

    @Test
    @DisplayName("Each genre is created with its own concrete class")
    void createsConcreteClassPerGenre() {
        assertInstanceOf(ActionMovie.class,
                MovieFactory.createMovie(MovieGenre.ACTION, "MV-100", "Neon Pursuit", 128, "PG-13", 12.50));
        assertInstanceOf(ComedyMovie.class,
                MovieFactory.createMovie(MovieGenre.COMEDY, "MV-101", "Wedding Committee", 104, "PG", 10.00));
        assertInstanceOf(DramaMovie.class,
                MovieFactory.createMovie(MovieGenre.DRAMA, "MV-102", "Letters from Alexandria", 122, "PG-13", 11.00));
        assertInstanceOf(SciFiMovie.class,
                MovieFactory.createMovie(MovieGenre.SCI_FI, "MV-103", "Orbital Horizon", 141, "PG-13", 14.00));
        assertInstanceOf(AnimationMovie.class,
                MovieFactory.createMovie(MovieGenre.ANIMATION, "MV-104", "Sky Pirates", 96, "G", 9.50));
    }

    @Test
    @DisplayName("The genre of the created movie matches the requested genre")
    void createdMovieKeepsRequestedGenre() {
        for (MovieGenre genre : MovieFactory.supportedGenres()) {
            Movie movie = MovieFactory.createMovie(genre, "MV-200", "Test Title", 100, null, 10.00);
            assertEquals(genre, movie.getGenre());
            assertEquals(genre.getDisplayName(), movie.getGenreLabel());
        }
    }

    @Test
    @DisplayName("A missing age rating falls back to the genre default")
    void appliesGenreDefaultAgeRating() {
        Movie sciFi = MovieFactory.createMovie(MovieGenre.SCI_FI, "MV-201", "Quiet Machines", 118, null, 13.50);
        Movie animation = MovieFactory.createMovie(MovieGenre.ANIMATION, "MV-202", "The Little Lantern", 88, "  ", 9.00);

        assertEquals(MovieGenre.SCI_FI.getDefaultAgeRating(), sciFi.getAgeRating());
        assertEquals(MovieGenre.ANIMATION.getDefaultAgeRating(), animation.getAgeRating());
    }

    @Test
    @DisplayName("Genre surcharges follow the catalog pricing rules")
    void appliesGenreSurcharges() {
        assertEquals(0.10, MovieFactory.createMovie(MovieGenre.ACTION, "MV-203", "Neon Pursuit", 128, null, 12.50).getGenreSurcharge());
        assertEquals(0.0, MovieFactory.createMovie(MovieGenre.COMEDY, "MV-204", "Wedding Committee", 104, null, 10.00).getGenreSurcharge());
        assertEquals(0.0, MovieFactory.createMovie(MovieGenre.DRAMA, "MV-205", "Letters from Alexandria", 122, null, 11.00).getGenreSurcharge());
        assertEquals(0.12, MovieFactory.createMovie(MovieGenre.SCI_FI, "MV-206", "Orbital Horizon", 141, null, 14.00).getGenreSurcharge());
        assertEquals(0.05, MovieFactory.createMovie(MovieGenre.ANIMATION, "MV-207", "Sky Pirates", 96, null, 9.50).getGenreSurcharge());
    }

    @Test
    @DisplayName("Family and large format flags differ per genre")
    void exposesGenreFlags() {
        Movie comedy = MovieFactory.createMovie(MovieGenre.COMEDY, "MV-208", "Wedding Committee", 104, null, 10.00);
        Movie action = MovieFactory.createMovie(MovieGenre.ACTION, "MV-209", "Neon Pursuit", 128, null, 12.50);
        Movie drama = MovieFactory.createMovie(MovieGenre.DRAMA, "MV-210", "Letters from Alexandria", 122, null, 11.00);

        assertTrue(comedy.isFamilyFriendly());
        assertFalse(comedy.isLargeFormatPreferred());
        assertTrue(action.isLargeFormatPreferred());
        assertFalse(action.isFamilyFriendly());
        assertFalse(drama.isFamilyFriendly());
        assertFalse(drama.isLargeFormatPreferred());
    }

    @Test
    @DisplayName("A missing genre or invalid movie data is rejected")
    void rejectsInvalidInput() {
        assertThrows(IllegalArgumentException.class,
                () -> MovieFactory.createMovie(null, "MV-211", "Neon Pursuit", 128, null, 12.50));
        assertThrows(IllegalArgumentException.class,
                () -> MovieFactory.createMovie(MovieGenre.ACTION, " ", "Neon Pursuit", 128, null, 12.50));
        assertThrows(IllegalArgumentException.class,
                () -> MovieFactory.createMovie(MovieGenre.ACTION, "MV-212", " ", 128, null, 12.50));
        assertThrows(IllegalArgumentException.class,
                () -> MovieFactory.createMovie(MovieGenre.ACTION, "MV-213", "Neon Pursuit", 0, null, 12.50));
        assertThrows(IllegalArgumentException.class,
                () -> MovieFactory.createMovie(MovieGenre.ACTION, "MV-214", "Neon Pursuit", 128, null, -1));
        assertThrows(IllegalArgumentException.class,
                () -> MovieFactory.createMovie(MovieGenre.ACTION, "MV-215", "Neon Pursuit", 128, null, Double.NaN));
        assertThrows(IllegalArgumentException.class,
                () -> MovieFactory.createMovie(MovieGenre.ACTION, "MV-216", "Neon Pursuit", 128, null, Double.POSITIVE_INFINITY));
    }

    @Test
    @DisplayName("Five genres are supported")
    void listsSupportedGenres() {
        assertEquals(5, MovieFactory.supportedGenres().size());
        assertEquals(MovieGenre.ACTION, MovieFactory.supportedGenres().get(0));
    }
}
