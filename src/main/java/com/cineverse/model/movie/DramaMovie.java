package com.cineverse.model.movie;

/**
 * Drama: no surcharge.
 */
// [Pattern: Factory Method - ConcreteProduct] Created by MovieFactory for MovieGenre.DRAMA.
public class DramaMovie extends Movie {

    private static final double GENRE_SURCHARGE = 0.0;

    /**
     * Creates the movie. Use {@link MovieFactory} instead of calling this directly.
     *
     * @param id        unique catalog identifier
     * @param details   title, running time and the other facts about the movie
     * @param basePrice ticket price before the genre, hall and seat are applied
     */
    public DramaMovie(String id, MovieDetails details, double basePrice) {
        super(id, details, GENRE_SURCHARGE, basePrice);
    }
}
