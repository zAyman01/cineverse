package com.cineverse.model.movie;

/**
 * Action movie: 10% surcharge and recommended for large format halls.
 */
// [Pattern: Factory Method - ConcreteProduct] Created by MovieFactory for MovieGenre.ACTION.
public class ActionMovie extends Movie {

    private static final double GENRE_SURCHARGE = 0.10;

    /**
     * Creates the movie. Use {@link MovieFactory} instead of calling this directly.
     *
     * @param id        unique catalog identifier
     * @param details   title, running time and the other facts about the movie
     * @param basePrice ticket price before the genre, hall and seat are applied
     */
    public ActionMovie(String id, MovieDetails details, double basePrice) {
        super(id, details, GENRE_SURCHARGE, basePrice);
    }

    /** {@inheritDoc} */
    @Override
    public boolean isLargeFormatPreferred() {
        return true;
    }
}
