package com.cineverse.api;

import com.cineverse.catalog.Catalog;
import com.cineverse.model.movie.Movie;
import com.cineverse.model.movie.MovieDetails;
import com.cineverse.model.movie.MovieFactory;
import com.cineverse.model.movie.MovieGenre;
import com.cineverse.util.JsonUtil;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Movie endpoints.
 *
 * <ul>
 *   <li>{@code GET /api/movies?genre=&q=} lists movies, optionally by genre and title text</li>
 *   <li>{@code POST /api/movies} adds a movie through {@link MovieFactory}</li>
 * </ul>
 */
public final class MovieApiHandler {

    private final Catalog catalog;

    private MovieApiHandler(Catalog catalog) {
        this.catalog = catalog;
    }

    /**
     * Adds the endpoints to a server.
     *
     * @param server  server to extend
     * @param catalog catalog to read and change
     */
    public static void register(HttpServer server, Catalog catalog) {
        MovieApiHandler handler = new MovieApiHandler(catalog);
        server.createContext("/api/movies", ApiSupport.endpoint(handler::handle));
    }

    private void handle(HttpExchange exchange) throws IOException {
        switch (exchange.getRequestMethod()) {
            case "GET" -> listMovies(exchange);
            case "POST" -> addMovie(exchange);
            default -> throw new ApiSupport.MethodNotAllowedException("GET, POST", exchange);
        }
    }

    private void listMovies(HttpExchange exchange) throws IOException {
        String genreText = ApiSupport.queryParam(exchange, "genre");
        MovieGenre genre = genreText == null ? null : MovieGenre.fromLabel(genreText);
        List<MovieResponse> movies = catalog.listMovies(genre, ApiSupport.queryParam(exchange, "q")).stream()
                .map(MovieResponse::of)
                .toList();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("count", movies.size());
        response.put("genres", MovieFactory.supportedGenres().stream().map(GenreOption::of).toList());
        response.put("movies", movies);
        ApiSupport.sendJson(exchange, 200, response);
    }

    private void addMovie(HttpExchange exchange) throws IOException {
        JsonObject body = ApiSupport.readJson(exchange);
        MovieGenre genre = MovieGenre.fromLabel(JsonUtil.requiredString(body, "genre"));
        String title = JsonUtil.requiredString(body, "title");
        int durationMinutes = JsonUtil.requiredInt(body, "durationMinutes");
        double basePrice = JsonUtil.requiredDouble(body, "basePrice");
        String ageRating = JsonUtil.optionalString(body, "ageRating");

        MovieDetails details = new MovieDetails(genre, title, durationMinutes, ageRating);
        Movie movie = catalog.addMovie(MovieFactory.createMovie(catalog.nextMovieId(), details, basePrice));
        ApiSupport.sendJson(exchange, 201, MovieResponse.of(movie));
    }

    /** A genre the user can choose. */
    private record GenreOption(String name, String label, String defaultAgeRating) {

        static GenreOption of(MovieGenre genre) {
            return new GenreOption(genre.name(), genre.getDisplayName(), genre.getDefaultAgeRating());
        }
    }
}
