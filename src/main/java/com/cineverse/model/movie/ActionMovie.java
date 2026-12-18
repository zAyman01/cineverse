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
     * @param id              unique catalog identifier
     * @param title           title of the movie
     * @param durationMinutes running time in minutes
     * @param ageRating       age rating shown in the catalog
     * @param basePrice       ticket price before the genre, hall and seat are applied
     */
    public ActionMovie(String id, String title, int durationMinutes, String ageRating, double basePrice) {
        super(MovieGenre.ACTION, GENRE_SURCHARGE, id, title, durationMinutes, ageRating, basePrice);
    }

    /** {@inheritDoc} */
    @Override
    public boolean isLargeFormatPreferred() {
        return true;
    }
}
