package com.cineverse;

import com.cineverse.catalog.ITunesMovieSource;
import com.cineverse.desktop.DesktopApp;
import com.cineverse.model.movie.MovieDetails;
import com.cineverse.server.CineVerseServer;
import com.cineverse.service.TicketBookingSystem;
import com.cineverse.util.SeedDataLoader;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Starts CineVerse: starts the embedded server, opens the window and downloads the current movies.
 * Closing the window ends the application.
 *
 * <p>Optional arguments:
 * <ul>
 *   <li>{@code --port <number>} uses a fixed port instead of any free one</li>
 *   <li>{@code --no-window} starts only the server, for example to use a browser</li>
 * </ul>
 */
public final class Main {

    /** Lets the operating system choose a free port, so the start never fails because of a used one. */
    private static final int ANY_FREE_PORT = 0;

    private Main() {
    }

    /**
     * Starts the application.
     *
     * @param args optional arguments, see the class description
     */
    public static void main(String[] args) {
        CompletableFuture<Void> loading = CompletableFuture.runAsync(Main::loadCurrentMovies);
        CineVerseServer server = new CineVerseServer(readPort(args));
        try {
            server.start();
        } catch (IOException ex) {
            System.err.println("[CineVerse] The server could not start: " + ex.getMessage());
            System.exit(1);
        }

        if (Arrays.asList(args).contains("--no-window")) {
            loading.join();
            System.out.println("[CineVerse] Running at " + server.getBaseUrl());
        } else {
            DesktopApp.open(server.getBaseUrl(), loading);
            server.stop();
            System.exit(0);
        }
    }

    /** Shows the movies people watch right now. Without internet, the built-in movies stay. */
    private static void loadCurrentMovies() {
        try {
            List<MovieDetails> movies = ITunesMovieSource.downloadMovies();
            if (!movies.isEmpty()) {
                SeedDataLoader.replaceMovies(
                        TicketBookingSystem.getInstance().getCatalog(), movies, LocalDate.now());
            }
        } catch (IOException ex) {
            System.out.println("[CineVerse] Using the built-in movies, the current ones are not available: " + ex);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    private static int readPort(String[] args) {
        int flag = Arrays.asList(args).indexOf("--port");
        if (flag < 0) {
            return ANY_FREE_PORT;
        }
        try {
            return Integer.parseInt(args[flag + 1]);
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException ex) {
            System.err.println("[CineVerse] --port needs a number. Using any free port.");
            return ANY_FREE_PORT;
        }
    }
}
