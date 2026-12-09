package com.cineverse.model.movie;

/**
 * Animation movie with a small surcharge and family friendly defaults.
 *
 * <p>Created through {@link MovieFactory}; the genre surcharge is applied on top of the
 * base price when a showtime price is calculated.
 */
// [Pattern: Factory Method - ConcreteProduct] Animation title with a 5% surcharge, marked as family friendly.
public class AnimationMovie extends Movie {

    private static final double GENRE_SURCHARGE = 0.05;

    /**
     * Creates an AnimationMovie entry for the catalog.
     *
     * @param id              unique catalog identifier
     * @param title           commercial title of the movie
     * @param durationMinutes running time in minutes
     * @param ageRating       age rating shown in the catalog
     * @param basePrice       base ticket price before modifiers
     */
    public AnimationMovie(String id, String title, int durationMinutes, String ageRating, double basePrice) {
        super(id, title, durationMinutes, ageRating, basePrice);
    }

    /**
     * Returns the genre of this movie.
     *
     * @return {@link MovieGenre#ANIMATION}
     */
    @Override
    public MovieGenre getGenre() {
        return MovieGenre.ANIMATION;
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
