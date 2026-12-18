package com.cineverse.model.movie;

import com.cineverse.util.Validate;

/**
 * Everything known about a movie before it gets a catalog identifier and a price. Texts that are
 * not known, from the release year to the trailer, are empty.
 *
 * @param genre           genre, decides which {@link Movie} class is created
 * @param title           title of the movie
 * @param durationMinutes running time in minutes, must be positive
 * @param ageRating       age rating, or {@code null} to use the default of the genre
 * @param releaseYear     year of the first release, for example {@code "2026"}
 * @param director        name of the director
 * @param description     short summary of the story
 * @param posterUrl       web address of the poster image
 * @param trailerUrl      web address of the trailer video
 */
public record MovieDetails(
        MovieGenre genre,
        String title,
        int durationMinutes,
        String ageRating,
        String releaseYear,
        String director,
        String description,
        String posterUrl,
        String trailerUrl) {

    /**
     * Checks the values and fills in the default age rating.
     *
     * @throws IllegalArgumentException if the genre or title is missing or the duration is not positive
     */
    public MovieDetails {
        Validate.requirePresent(genre, "Movie genre");
        title = Validate.requireText(title, "Movie title");
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Duration must be positive, got: " + durationMinutes);
        }
        ageRating = ageRating == null || ageRating.isBlank() ? genre.getDefaultAgeRating() : ageRating.trim();
    }

    /**
     * Creates the details of a movie when only the most important facts are known.
     *
     * @param genre           genre of the movie
     * @param title           title of the movie
     * @param durationMinutes running time in minutes
     * @param ageRating       age rating, or {@code null} to use the default of the genre
     */
    public MovieDetails(MovieGenre genre, String title, int durationMinutes, String ageRating) {
        this(genre, title, durationMinutes, ageRating, "", "", "", "", "");
    }
}
