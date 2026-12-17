package com.cineverse.api;

import com.cineverse.model.movie.Movie;

/**
 * JSON form of a {@link Movie}.
 *
 * @param id                   movie identifier
 * @param title                movie title
 * @param genre                genre constant, for example {@code "SCI_FI"}
 * @param genreLabel           genre name shown to the user, for example {@code "Sci-Fi"}
 * @param durationMinutes      running time in minutes
 * @param ageRating            age rating
 * @param basePrice            ticket price before the genre, hall and seat are applied
 * @param genreSurcharge       fraction the genre adds to the price
 * @param familyFriendly       whether the movie suits families
 * @param largeFormatPreferred whether IMAX or 4DX is recommended
 */
record MovieResponse(
        String id,
        String title,
        String genre,
        String genreLabel,
        int durationMinutes,
        String ageRating,
        double basePrice,
        double genreSurcharge,
        boolean familyFriendly,
        boolean largeFormatPreferred) {

    static MovieResponse of(Movie movie) {
        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getGenre().name(),
                movie.getGenreLabel(),
                movie.getDurationMinutes(),
                movie.getAgeRating(),
                movie.getBasePrice(),
                movie.getGenreSurcharge(),
                movie.isFamilyFriendly(),
                movie.isLargeFormatPreferred());
    }
}
