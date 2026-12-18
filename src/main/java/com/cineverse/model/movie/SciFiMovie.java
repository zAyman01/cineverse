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
     * @param id              unique catalog identifier
     * @param title           title of the movie
     * @param durationMinutes running time in minutes
     * @param ageRating       age rating shown in the catalog
     * @param basePrice       ticket price before the genre, hall and seat are applied
     */
    public SciFiMovie(String id, String title, int durationMinutes, String ageRating, double basePrice) {
        super(MovieGenre.SCI_FI, GENRE_SURCHARGE, id, title, durationMinutes, ageRating, basePrice);
    }

    /** {@inheritDoc} */
    @Override
    public boolean isLargeFormatPreferred() {
        return true;
    }
}
