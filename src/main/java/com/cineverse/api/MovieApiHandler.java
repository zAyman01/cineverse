package com.cineverse.api;

import com.cineverse.catalog.Catalog;
import com.cineverse.model.movie.Movie;
import com.cineverse.model.movie.MovieFactory;
import com.cineverse.model.movie.MovieGenre;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Serves the movie catalog at {@code /api/movies}.
 *
 * <p>{@code GET} lists the catalog and accepts an optional {@code genre} and {@code q} filter;
 * {@code POST} adds a movie through {@link MovieFactory}.
 */
public class MovieApiHandler implements HttpHandler {

    private final Catalog catalog;

    /**
     * Creates the handler for a catalog.
     *
     * @param catalog catalog the endpoint reads from and writes to
     */
    public MovieApiHandler(Catalog catalog) {
        this.catalog = catalog;
    }

    /**
     * Dispatches a request to the list or create operation.
     *
     * @param exchange current request
     * @throws IOException if the response cannot be written
     */
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            if ("GET".equalsIgnoreCase(method)) {
                listMovies(exchange);
            } else if ("POST".equalsIgnoreCase(method)) {
                createMovie(exchange);
            } else {
                exchange.getResponseHeaders().set("Allow", "GET, POST");
                ApiSupport.sendError(exchange, 405, "Method not allowed: " + method);
            }
        } catch (NoSuchElementException ex) {
            ApiSupport.sendError(exchange, 404, ex.getMessage());
        } catch (IllegalArgumentException ex) {
            ApiSupport.sendError(exchange, 400, ex.getMessage());
        } catch (RuntimeException ex) {
            ApiSupport.sendError(exchange, 500, "Unexpected error: " + ex.getMessage());
        }
    }

    private void listMovies(HttpExchange exchange) throws IOException {
        String genreParam = ApiSupport.queryParam(exchange, "genre");
        MovieGenre genre = (genreParam == null || genreParam.isBlank()) ? null : MovieGenre.fromLabel(genreParam);
        String query = ApiSupport.queryParam(exchange, "q");

        List<Map<String, Object>> movies = new ArrayList<>();
        for (Movie movie : catalog.listMovies(genre, query)) {
            movies.add(toView(movie));
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("count", movies.size());
        payload.put("genres", genreOptions());
        payload.put("movies", movies);
        ApiSupport.sendJson(exchange, 200, payload);
    }

    private void createMovie(HttpExchange exchange) throws IOException {
        JsonObject body = ApiSupport.parseObject(ApiSupport.readBody(exchange));
        MovieGenre genre = MovieGenre.fromLabel(ApiSupport.requiredString(body, "genre"));
        String title = ApiSupport.requiredString(body, "title");
        int durationMinutes = ApiSupport.requiredInt(body, "durationMinutes");
        double basePrice = ApiSupport.requiredDouble(body, "basePrice");
        String ageRating = ApiSupport.optionalString(body, "ageRating");
        String id = ApiSupport.optionalString(body, "id");
        if (id == null) {
            id = nextMovieId();
        }

        Movie movie = MovieFactory.createMovie(genre, id, title, durationMinutes, ageRating, basePrice);
        catalog.addMovie(movie);
        ApiSupport.sendJson(exchange, 201, toView(movie));
    }

    private String nextMovieId() {
        int sequence = catalog.getMovieCount() + 1;
        String candidate = String.format("MV-%03d", sequence);
        while (catalog.findMovie(candidate).isPresent()) {
            sequence++;
            candidate = String.format("MV-%03d", sequence);
        }
        return candidate;
    }

    private List<Map<String, Object>> genreOptions() {
        List<Map<String, Object>> options = new ArrayList<>();
        for (MovieGenre genre : MovieFactory.supportedGenres()) {
            Map<String, Object> option = new LinkedHashMap<>();
            option.put("name", genre.name());
            option.put("label", genre.getDisplayName());
            option.put("defaultAgeRating", genre.getDefaultAgeRating());
            options.add(option);
        }
        return options;
    }

    private Map<String, Object> toView(Movie movie) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("id", movie.getId());
        view.put("title", movie.getTitle());
        view.put("genre", movie.getGenre().name());
        view.put("genreLabel", movie.getGenreLabel());
        view.put("durationMinutes", movie.getDurationMinutes());
        view.put("ageRating", movie.getAgeRating());
        view.put("basePrice", movie.getBasePrice());
        view.put("genreSurcharge", movie.getGenreSurcharge());
        view.put("familyFriendly", movie.isFamilyFriendly());
        view.put("largeFormatPreferred", movie.isLargeFormatPreferred());
        return view;
    }
}
