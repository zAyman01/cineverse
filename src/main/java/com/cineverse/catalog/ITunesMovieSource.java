package com.cineverse.catalog;

import com.cineverse.model.movie.MovieDetails;
import com.cineverse.model.movie.MovieGenre;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 * Downloads real movies from the public Apple iTunes service, which needs no account and no key.
 *
 * <p>Two requests are enough: the chart names the most popular movies, and the lookup returns the
 * running time, age rating, description, poster and trailer of all of them.
 */
public final class ITunesMovieSource {

    private static final String CHART_URL = "https://itunes.apple.com/us/rss/topmovies/limit=100/json";
    private static final String LOOKUP_URL = "https://itunes.apple.com/lookup?country=us&id=";
    private static final Duration TIMEOUT = Duration.ofSeconds(8);

    private static final int MAX_MOVIES_PER_GENRE = 3;
    private static final int MILLISECONDS_PER_MINUTE = 60_000;

    /** iTunes genres and the CineVerse genre that fits. Movies of any other genre are skipped. */
    private static final Map<String, MovieGenre> GENRES = Map.of(
            "Action & Adventure", MovieGenre.ACTION,
            "Comedy", MovieGenre.COMEDY,
            "Drama", MovieGenre.DRAMA,
            "Romance", MovieGenre.DRAMA,
            "Thriller", MovieGenre.DRAMA,
            "Sci-Fi & Fantasy", MovieGenre.SCI_FI,
            "Kids & Family", MovieGenre.ANIMATION);

    private ITunesMovieSource() {
    }

    /**
     * Downloads the most popular movies of the latest years, a few for every genre.
     *
     * @return movies, newest year first
     * @throws IOException          if the service cannot be reached or sends an unexpected answer
     * @throws InterruptedException if the thread is interrupted while waiting
     */
    public static List<MovieDetails> downloadMovies() throws IOException, InterruptedException {
        HttpClient client = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
        try {
            String movieIds = readChart(download(client, CHART_URL));
            return readMovies(download(client, LOOKUP_URL + movieIds));
        } catch (RuntimeException ex) {
            throw new IOException("Unexpected answer from iTunes", ex);
        }
    }

    private static String download(HttpClient client, String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).timeout(TIMEOUT).build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("iTunes answered with HTTP " + response.statusCode());
        }
        return response.body();
    }

    /** Returns the identifiers of the movies in the chart, separated by commas. */
    static String readChart(String chartJson) {
        JsonObject feed = JsonParser.parseString(chartJson).getAsJsonObject().getAsJsonObject("feed");
        return objects(feed, "entry").stream()
                .map(entry -> entry.getAsJsonObject("id").getAsJsonObject("attributes").get("im:id").getAsString())
                .collect(Collectors.joining(","));
    }

    /** Picks the movies of each supported genre. The answer must be in chart order, most popular first. */
    static List<MovieDetails> readMovies(String lookupJson) {
        JsonObject answer = JsonParser.parseString(lookupJson).getAsJsonObject();
        List<JsonObject> newestYearFirst = objects(answer, "results").stream()
                .filter(ITunesMovieSource::isUsable)
                // Sorting keeps the chart order of movies from the same year.
                .sorted(Comparator.comparing(ITunesMovieSource::releaseYear).reversed())
                .toList();

        Map<MovieGenre, Integer> moviesPerGenre = new EnumMap<>(MovieGenre.class);
        List<MovieDetails> movies = new ArrayList<>();
        for (JsonObject movie : newestYearFirst) {
            MovieGenre genre = GENRES.get(text(movie, "primaryGenreName"));
            if (moviesPerGenre.merge(genre, 1, Integer::sum) <= MAX_MOVIES_PER_GENRE) {
                movies.add(toDetails(movie, genre));
            }
        }
        return movies;
    }

    private static boolean isUsable(JsonObject movie) {
        return GENRES.containsKey(text(movie, "primaryGenreName"))
                && !text(movie, "trackName").isBlank()
                && movie.has("trackTimeMillis")
                && movie.get("trackTimeMillis").getAsInt() >= MILLISECONDS_PER_MINUTE;
    }

    private static String releaseYear(JsonObject movie) {
        return text(movie, "releaseDate").split("-")[0];
    }

    private static MovieDetails toDetails(JsonObject movie, MovieGenre genre) {
        return new MovieDetails(
                genre,
                text(movie, "trackName"),
                movie.get("trackTimeMillis").getAsInt() / MILLISECONDS_PER_MINUTE,
                text(movie, "contentAdvisoryRating"),
                releaseYear(movie),
                text(movie, "artistName"),
                text(movie, "longDescription"),
                // The service returns a thumbnail. Its size is part of the address, so a larger one can be requested.
                text(movie, "artworkUrl100").replace("100x100bb", "400x600bb"),
                text(movie, "previewUrl"));
    }

    private static List<JsonObject> objects(JsonObject parent, String field) {
        return StreamSupport.stream(parent.getAsJsonArray(field).spliterator(), false)
                .map(JsonElement::getAsJsonObject)
                .toList();
    }

    private static String text(JsonObject movie, String field) {
        return movie.has(field) ? movie.get(field).getAsString() : "";
    }
}
