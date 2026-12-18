package com.cineverse.catalog;

import com.cineverse.model.movie.MovieDetails;
import com.cineverse.model.movie.MovieGenre;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Verifies how answers of the iTunes service are read. The tests never use the network. */
class ITunesMovieSourceTest {

    private static String movie(String title, String genre, String releaseDate) {
        return """
                {"trackName": "%s", "primaryGenreName": "%s", "releaseDate": "%s", "trackTimeMillis": 7721250,
                 "contentAdvisoryRating": "R", "longDescription": "A story.", "artistName": "A Director",
                 "previewUrl": "https://example.com/trailer.m4v",
                 "artworkUrl100": "https://example.com/poster.jpg/100x100bb.jpg"}""".formatted(title, genre, releaseDate);
    }

    private static List<MovieDetails> read(String... movies) {
        return ITunesMovieSource.readMovies("{\"results\": [" + String.join(",", movies) + "]}");
    }

    @Test
    @DisplayName("The chart is reduced to the movie identifiers")
    void readsChart() {
        String chart = """
                {"feed": {"entry": [{"id": {"attributes": {"im:id": "11"}}}, {"id": {"attributes": {"im:id": "22"}}}]}}
                """;
        assertEquals("11,22", ITunesMovieSource.readChart(chart));
    }

    @Test
    @DisplayName("A movie keeps its facts and gets a large poster")
    void readsMovie() {
        MovieDetails expected = new MovieDetails(MovieGenre.SCI_FI, "Dune", 128, "R", "2021", "A Director", "A story.",
                "https://example.com/poster.jpg/400x600bb.jpg", "https://example.com/trailer.m4v");
        assertEquals(List.of(expected), read(movie("Dune", "Sci-Fi & Fantasy", "2021-09-15")));
    }

    @Test
    @DisplayName("Three movies of a genre are kept: the latest year first, then the chart order")
    void keepsNewestPerGenre() {
        List<MovieDetails> movies = read(
                movie("Oldest", "Comedy", "1990-01-01"),
                movie("Popular", "Comedy", "2026-01-01"),
                movie("Less popular", "Comedy", "2026-08-01"),
                movie("Third", "Comedy", "2010-01-01"),
                movie("Drama", "Drama", "1980-01-01"));
        assertEquals(List.of("Popular", "Less popular", "Third", "Drama"),
                movies.stream().map(MovieDetails::title).toList());
    }

    @Test
    @DisplayName("Movies with an unsupported genre or without a running time are skipped")
    void skipsUnusableMovies() {
        assertEquals(List.of(), read(
                movie("Scary", "Horror", "2026-01-01"),
                "{\"trackName\": \"Not finished\", \"primaryGenreName\": \"Drama\"}"));
    }

    @Test
    @DisplayName("A missing rating, description or poster does not stop the import")
    void acceptsMissingExtras() {
        MovieDetails details = read(
                "{\"trackName\": \"Plain\", \"primaryGenreName\": \"Drama\", \"trackTimeMillis\": 6000000}").get(0);
        assertEquals("PG-13", details.ageRating());
        assertEquals("", details.description());
        assertEquals("", details.posterUrl());
    }
}
