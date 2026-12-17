package com.cineverse.model.movie;

/**
 * Animated movie: 5% surcharge and suitable for families.
 */
// [Pattern: Factory Method - ConcreteProduct] Created by MovieFactory for MovieGenre.ANIMATION.
public class AnimationMovie extends Movie {

    private static final double GENRE_SURCHARGE = 0.05;

    /**
     * Creates the movie. Use {@link MovieFactory} instead of calling this directly.
     *
     * @param id              unique catalog identifier
     * @param title           title of the movie
     * @param durationMinutes running time in minutes
     * @param ageRating       age rating shown in the catalog
     * @param basePrice       ticket price before the genre, hall and seat are applied
     */
    public AnimationMovie(String id, String title, int durationMinutes, String ageRating, double basePrice) {
        super(MovieGenre.ANIMATION, GENRE_SURCHARGE, id, title, durationMinutes, ageRating, basePrice);
    }

    /** {@inheritDoc} */
    @Override
    public boolean isFamilyFriendly() {
        return true;
    }
}
