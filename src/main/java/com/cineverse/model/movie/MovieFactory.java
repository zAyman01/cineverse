package com.cineverse.model.movie;

import com.cineverse.util.PatternTraceLogger;
import com.cineverse.util.Validate;

import java.util.List;

/**
 * Creates the concrete {@link Movie} used for a requested genre.
 *
 * <p>Catalog and admin code depends only on {@link Movie} and {@link MovieGenre}; the
 * mapping from a genre to its class stays here.
 */
// [Pattern: Factory Method - Creator] Instantiates the right Movie subclass for a genre.
public final class MovieFactory {

    private MovieFactory() {
    }

    /**
     * Creates the movie class that belongs to the genre in the details.
     *
     * @param id        unique catalog identifier
     * @param details   genre, title and the other facts about the movie
     * @param basePrice ticket price before the genre, hall and seat are applied
     * @return an instance of the concrete genre class
     * @throws IllegalArgumentException if a value is missing or out of range
     */
    public static Movie createMovie(String id, MovieDetails details, double basePrice) {
        Validate.requirePresent(details, "Movie details");
        Movie movie = switch (details.genre()) {
            case ACTION -> new ActionMovie(id, details, basePrice);
            case COMEDY -> new ComedyMovie(id, details, basePrice);
            case DRAMA -> new DramaMovie(id, details, basePrice);
            case SCI_FI -> new SciFiMovie(id, details, basePrice);
            case ANIMATION -> new AnimationMovie(id, details, basePrice);
        };
        PatternTraceLogger.getInstance().record("Factory Method", "MovieFactory",
                "Created " + movie.getClass().getSimpleName() + " " + movie.getId());
        return movie;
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
