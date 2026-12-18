package com.cineverse.model.movie;

/**
 * Comedy: no surcharge.
 */
// [Pattern: Factory Method - ConcreteProduct] Created by MovieFactory for MovieGenre.COMEDY.
public class ComedyMovie extends Movie {

    private static final double GENRE_SURCHARGE = 0.0;

    /**
     * Creates the movie. Use {@link MovieFactory} instead of calling this directly.
     *
     * @param id        unique catalog identifier
     * @param details   title, running time and the other facts about the movie
     * @param basePrice ticket price before the genre, hall and seat are applied
     */
    public ComedyMovie(String id, MovieDetails details, double basePrice) {
        super(id, details, GENRE_SURCHARGE, basePrice);
    }
}
