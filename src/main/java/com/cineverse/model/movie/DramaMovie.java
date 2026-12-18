package com.cineverse.model.movie;

/**
 * Drama: no surcharge.
 */
// [Pattern: Factory Method - ConcreteProduct] Created by MovieFactory for MovieGenre.DRAMA.
public class DramaMovie extends Movie {

    private static final double GENRE_SURCHARGE = 0.0;

    /**
     * Creates the movie. Use {@link MovieFactory} instead of calling this directly.
     *
     * @param id              unique catalog identifier
     * @param title           title of the movie
     * @param durationMinutes running time in minutes
     * @param ageRating       age rating shown in the catalog
     * @param basePrice       ticket price before the genre, hall and seat are applied
     */
    public DramaMovie(String id, String title, int durationMinutes, String ageRating, double basePrice) {
        super(MovieGenre.DRAMA, GENRE_SURCHARGE, id, title, durationMinutes, ageRating, basePrice);
    }
}
