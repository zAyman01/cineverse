package com.cineverse.model.movie;

/**
 * Science fiction movie with a premium surcharge for large format halls.
 *
 * <p>Created through {@link MovieFactory}; the genre surcharge is applied on top of the
 * base price when a showtime price is calculated.
 */
// [Pattern: Factory Method - ConcreteProduct] Sci-Fi title with a 12% surcharge, recommended for large format halls.
public class SciFiMovie extends Movie {

    private static final double GENRE_SURCHARGE = 0.12;

    /**
     * Creates a SciFiMovie entry for the catalog.
     *
     * @param id              unique catalog identifier
     * @param title           commercial title of the movie
     * @param durationMinutes running time in minutes
     * @param ageRating       age rating shown in the catalog
     * @param basePrice       base ticket price before modifiers
     */
    public SciFiMovie(String id, String title, int durationMinutes, String ageRating, double basePrice) {
        super(id, title, durationMinutes, ageRating, basePrice);
    }

    /**
     * Returns the genre of this movie.
     *
     * @return {@link MovieGenre#SCI_FI}
     */
    @Override
    public MovieGenre getGenre() {
        return MovieGenre.SCI_FI;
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
