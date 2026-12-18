package com.cineverse.api;

import com.cineverse.model.movie.Movie;
import com.cineverse.model.movie.MovieDetails;

/**
 * JSON form of a {@link Movie}.
 *
 * @param id                   movie identifier
 * @param title                movie title
 * @param genre                genre constant, for example {@code "SCI_FI"}
 * @param genreLabel           genre name shown to the user, for example {@code "Sci-Fi"}
 * @param durationMinutes      running time in minutes
 * @param ageRating            age rating
 * @param releaseYear          year of the first release, empty if unknown
 * @param director             name of the director, empty if unknown
 * @param description          short summary of the story, empty if unknown
 * @param posterUrl            web address of the poster, empty if there is none
 * @param trailerUrl           web address of the trailer, empty if there is none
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
        String releaseYear,
        String director,
        String description,
        String posterUrl,
        String trailerUrl,
        double basePrice,
        double genreSurcharge,
        boolean familyFriendly,
        boolean largeFormatPreferred) {

    static MovieResponse of(Movie movie) {
        MovieDetails details = movie.getDetails();
        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getGenre().name(),
                movie.getGenreLabel(),
                movie.getDurationMinutes(),
                movie.getAgeRating(),
                details.releaseYear(),
                details.director(),
                details.description(),
                details.posterUrl(),
                details.trailerUrl(),
                movie.getBasePrice(),
                movie.getGenreSurcharge(),
                movie.isFamilyFriendly(),
                movie.isLargeFormatPreferred());
    }
}
