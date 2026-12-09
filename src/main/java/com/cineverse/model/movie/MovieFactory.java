package com.cineverse.model.movie;

import java.util.List;

/**
 * Creates the concrete {@link Movie} used for a requested genre.
 *
 * <p>Catalog and admin code depends only on {@link Movie} and {@link MovieGenre}; the
 * mapping from a genre to its class, default rating and pricing modifier stays here.
 */
// [Pattern: Factory Method - Creator] Instantiates the right Movie subclass for a genre.
public final class MovieFactory {

    private MovieFactory() {
    }

    /**
     * Creates a movie of the requested genre.
     *
     * @param genre           genre of the movie, must not be {@code null}
     * @param id              unique catalog identifier
     * @param title           commercial title of the movie
     * @param durationMinutes running time in minutes, must be positive
     * @param ageRating       age rating, or {@code null}/blank to use the genre default
     * @param basePrice       base ticket price before hall and genre modifiers
     * @return a configured instance of the concrete genre class
     * @throws IllegalArgumentException if the genre is missing or the movie data is invalid
     */
    public static Movie createMovie(MovieGenre genre, String id, String title, int durationMinutes,
                                    String ageRating, double basePrice) {
        if (genre == null) {
            throw new IllegalArgumentException("Movie genre is required");
        }
        String rating = (ageRating == null || ageRating.isBlank()) ? genre.getDefaultAgeRating() : ageRating;
        switch (genre) {
            case ACTION:
                return new ActionMovie(id, title, durationMinutes, rating, basePrice);
            case COMEDY:
                return new ComedyMovie(id, title, durationMinutes, rating, basePrice);
            case DRAMA:
                return new DramaMovie(id, title, durationMinutes, rating, basePrice);
            case SCI_FI:
                return new SciFiMovie(id, title, durationMinutes, rating, basePrice);
            case ANIMATION:
                return new AnimationMovie(id, title, durationMinutes, rating, basePrice);
            default:
                throw new IllegalArgumentException("Unsupported movie genre: " + genre);
        }
    }

    /**
     * Lists the genres the catalog can currently produce.
     *
     * @return every supported genre in declaration order
     */
    public static List<MovieGenre> supportedGenres() {
        return List.of(MovieGenre.values());
    }
}
