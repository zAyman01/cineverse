package com.cineverse.model.movie;

/**
 * Animated or family movie: 5% surcharge.
 */
// [Pattern: Factory Method - ConcreteProduct] Created by MovieFactory for MovieGenre.ANIMATION.
public class AnimationMovie extends Movie {

    private static final double GENRE_SURCHARGE = 0.05;

    /**
     * Creates the movie. Use {@link MovieFactory} instead of calling this directly.
     *
     * @param id        unique catalog identifier
     * @param details   title, running time and the other facts about the movie
     * @param basePrice ticket price before the genre, hall and seat are applied
     */
    public AnimationMovie(String id, MovieDetails details, double basePrice) {
        super(id, details, GENRE_SURCHARGE, basePrice);
    }
}
