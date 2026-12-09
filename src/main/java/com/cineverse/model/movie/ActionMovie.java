package com.cineverse.model.movie;

/**
 * Action movie with a stunt-driven surcharge for premium screenings.
 *
 * <p>Created through {@link MovieFactory}; the genre surcharge is applied on top of the
 * base price when a showtime price is calculated.
 */
// [Pattern: Factory Method - ConcreteProduct] Action title priced with a 10% genre surcharge and recommended for large format halls.
public class ActionMovie extends Movie {

    private static final double GENRE_SURCHARGE = 0.10;

    /**
     * Creates an ActionMovie entry for the catalog.
     *
     * @param id              unique catalog identifier
     * @param title           commercial title of the movie
     * @param durationMinutes running time in minutes
     * @param ageRating       age rating shown in the catalog
     * @param basePrice       base ticket price before modifiers
     */
    public ActionMovie(String id, String title, int durationMinutes, String ageRating, double basePrice) {
        super(id, title, durationMinutes, ageRating, basePrice);
    }

    /**
     * Returns the genre of this movie.
     *
     * @return {@link MovieGenre#ACTION}
     */
    @Override
    public MovieGenre getGenre() {
        return MovieGenre.ACTION;
    }

    /**
     * Returns the surcharge this genre adds to the base price.
     *
     * @return fraction added to the base price
     */
    @Override
    public double getGenreSurcharge() {
        return GENRE_SURCHARGE;
    }

    /**
     * States whether the movie benefits from a premium large format hall.
     *
     * @return {@code true}, this genre is recommended for large format screens
     */
    @Override
    public boolean isLargeFormatPreferred() {
        return true;
    }
}
