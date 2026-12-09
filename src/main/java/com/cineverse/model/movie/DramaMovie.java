package com.cineverse.model.movie;

/**
 * Drama movie priced at the base rate of its hall.
 *
 * <p>Created through {@link MovieFactory}; the genre surcharge is applied on top of the
 * base price when a showtime price is calculated.
 */
// [Pattern: Factory Method - ConcreteProduct] Drama title priced at the base rate of its hall.
public class DramaMovie extends Movie {

    private static final double GENRE_SURCHARGE = 0.0;

    /**
     * Creates a DramaMovie entry for the catalog.
     *
     * @param id              unique catalog identifier
     * @param title           commercial title of the movie
     * @param durationMinutes running time in minutes
     * @param ageRating       age rating shown in the catalog
     * @param basePrice       base ticket price before modifiers
     */
    public DramaMovie(String id, String title, int durationMinutes, String ageRating, double basePrice) {
        super(id, title, durationMinutes, ageRating, basePrice);
    }

    /**
     * Returns the genre of this movie.
     *
     * @return {@link MovieGenre#DRAMA}
     */
    @Override
    public MovieGenre getGenre() {
        return MovieGenre.DRAMA;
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
}
