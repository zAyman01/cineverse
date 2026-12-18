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

    private static Movie createMovie(
            MovieGenre genre, String title, int durationMinutes, String ageRating, double basePrice) {
        return MovieFactory.createMovie(
                "MV-100", new MovieDetails(genre, title, durationMinutes, ageRating), basePrice);
    }

    @Test
    @DisplayName("Each genre is created with its own concrete class")
    void createsConcreteClassPerGenre() {
        assertInstanceOf(ActionMovie.class,
                createMovie(MovieGenre.ACTION, "Neon Pursuit", 128, "PG-13", 12.50));
        assertInstanceOf(ComedyMovie.class,
                createMovie(MovieGenre.COMEDY, "Wedding Committee", 104, "PG", 10.00));
        assertInstanceOf(DramaMovie.class,
                createMovie(MovieGenre.DRAMA, "Letters from Alexandria", 122, "PG-13", 11.00));
        assertInstanceOf(SciFiMovie.class,
                createMovie(MovieGenre.SCI_FI, "Orbital Horizon", 141, "PG-13", 14.00));
        assertInstanceOf(AnimationMovie.class,
                createMovie(MovieGenre.ANIMATION, "Sky Pirates", 96, "G", 9.50));
    }

    @Test
    @DisplayName("The genre of the created movie matches the requested genre")
    void createdMovieKeepsRequestedGenre() {
        for (MovieGenre genre : MovieFactory.supportedGenres()) {
            Movie movie = createMovie(genre, "Test Title", 100, null, 10.00);
            assertEquals(genre, movie.getGenre());
            assertEquals(genre.getDisplayName(), movie.getGenreLabel());
        }
    }

    @Test
    @DisplayName("A missing age rating falls back to the genre default")
    void appliesGenreDefaultAgeRating() {
        Movie sciFi = createMovie(MovieGenre.SCI_FI, "Quiet Machines", 118, null, 13.50);
        Movie animation = createMovie(MovieGenre.ANIMATION, "The Little Lantern", 88, "  ", 9.00);

        assertEquals(MovieGenre.SCI_FI.getDefaultAgeRating(), sciFi.getAgeRating());
        assertEquals(MovieGenre.ANIMATION.getDefaultAgeRating(), animation.getAgeRating());
    }

    @Test
    @DisplayName("Genre surcharges follow the catalog pricing rules")
    void appliesGenreSurcharges() {
        assertEquals(0.10, createMovie(MovieGenre.ACTION, "Neon Pursuit", 128, null, 12.50).getGenreSurcharge());
        assertEquals(0.0, createMovie(MovieGenre.COMEDY, "Wedding Committee", 104, null, 10.00).getGenreSurcharge());
        assertEquals(0.0, createMovie(MovieGenre.DRAMA, "Letters from Alexandria", 122, null, 11.00).getGenreSurcharge());
        assertEquals(0.12, createMovie(MovieGenre.SCI_FI, "Orbital Horizon", 141, null, 14.00).getGenreSurcharge());
        assertEquals(0.05, createMovie(MovieGenre.ANIMATION, "Sky Pirates", 96, null, 9.50).getGenreSurcharge());
    }

    @Test
    @DisplayName("The age rating decides the family flag and the genre decides the large format flag")
    void exposesGenreFlags() {
        Movie comedy = createMovie(MovieGenre.COMEDY, "Wedding Committee", 104, null, 10.00);
        Movie action = createMovie(MovieGenre.ACTION, "Neon Pursuit", 128, null, 12.50);
        Movie drama = createMovie(MovieGenre.DRAMA, "Letters from Alexandria", 122, null, 11.00);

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
                () -> createMovie(null, "Neon Pursuit", 128, null, 12.50));
        assertThrows(IllegalArgumentException.class,
                () -> MovieFactory.createMovie(" ",
                        new MovieDetails(MovieGenre.ACTION, "Neon Pursuit", 128, null), 12.50));
        assertThrows(IllegalArgumentException.class,
                () -> createMovie(MovieGenre.ACTION, " ", 128, null, 12.50));
        assertThrows(IllegalArgumentException.class,
                () -> createMovie(MovieGenre.ACTION, "Neon Pursuit", 0, null, 12.50));
        assertThrows(IllegalArgumentException.class,
                () -> createMovie(MovieGenre.ACTION, "Neon Pursuit", 128, null, -1));
        assertThrows(IllegalArgumentException.class,
                () -> createMovie(MovieGenre.ACTION, "Neon Pursuit", 128, null, Double.NaN));
        assertThrows(IllegalArgumentException.class,
                () -> createMovie(MovieGenre.ACTION, "Neon Pursuit", 128, null, Double.POSITIVE_INFINITY));
    }

    @Test
    @DisplayName("Five genres are supported")
    void listsSupportedGenres() {
        assertEquals(5, MovieFactory.supportedGenres().size());
        assertEquals(MovieGenre.ACTION, MovieFactory.supportedGenres().get(0));
    }
}
