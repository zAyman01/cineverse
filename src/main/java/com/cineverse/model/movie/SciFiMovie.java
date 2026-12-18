package com.cineverse.model.movie;

/**
 * Science fiction movie: 12% surcharge and recommended for large format halls.
 */
// [Pattern: Factory Method - ConcreteProduct] Created by MovieFactory for MovieGenre.SCI_FI.
public class SciFiMovie extends Movie {

    private static final double GENRE_SURCHARGE = 0.12;

    /**
     * Creates the movie. Use {@link MovieFactory} instead of calling this directly.
     *
     * @param id        unique catalog identifier
     * @param details   title, running time and the other facts about the movie
     * @param basePrice ticket price before the genre, hall and seat are applied
     */
    public SciFiMovie(String id, MovieDetails details, double basePrice) {
        super(id, details, GENRE_SURCHARGE, basePrice);
    }

    /** {@inheritDoc} */
    @Override
    public boolean isLargeFormatPreferred() {
        return true;
    }
}
