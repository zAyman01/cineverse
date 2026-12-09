package com.cineverse.model.movie;

/**
 * Comedy movie with no genre surcharge and family friendly defaults.
 *
 * <p>Created through {@link MovieFactory}; the genre surcharge is applied on top of the
 * base price when a showtime price is calculated.
 */
// [Pattern: Factory Method - ConcreteProduct] Comedy title with no surcharge, marked as family friendly.
public class ComedyMovie extends Movie {

    private static final double GENRE_SURCHARGE = 0.0;

    /**
     * Creates a ComedyMovie entry for the catalog.
     *
     * @param id              unique catalog identifier
     * @param title           commercial title of the movie
     * @param durationMinutes running time in minutes
     * @param ageRating       age rating shown in the catalog
     * @param basePrice       base ticket price before modifiers
     */
    public ComedyMovie(String id, String title, int durationMinutes, String ageRating, double basePrice) {
        super(id, title, durationMinutes, ageRating, basePrice);
    }

    /**
     * Returns the genre of this movie.
     *
     * @return {@link MovieGenre#COMEDY}
     */
    @Override
    public MovieGenre getGenre() {
        return MovieGenre.COMEDY;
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
     * States whether the movie is suitable for a family audience.
     *
     * @return {@code true}, this genre is family friendly
     */
    @Override
    public boolean isFamilyFriendly() {
        return true;
    }
}
