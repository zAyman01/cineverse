package com.cineverse;

import com.cineverse.server.CineVerseServer;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;

/**
 * Application entry point for CineVerse.
 *
 * <p>Starts the embedded HTTP server and optionally opens the modern Web GUI in the
 * system's default browser. Works identically when launched from IntelliJ IDEA,
 * Apache NetBeans (F6), or the Maven wrapper ({@code ./mvnw exec:java}).
 *
 * <p>Supported CLI flags:
 * <ul>
 *   <li>{@code --port <number>} — Custom TCP port (default: {@code 8080})</li>
 *   <li>{@code --no-browser} — Skip auto-opening the browser (useful for headless/CI runs)</li>
 * </ul>
 */
public class Main {

    private static final int DEFAULT_PORT = 8080;

    /**
     * Launches the CineVerse server.
     *
     * @param args optional CLI arguments ({@code --port}, {@code --no-browser})
     */
    public static void main(String[] args) {
        int port = parsePort(args, DEFAULT_PORT);
        boolean openBrowser = !hasFlag(args, "--no-browser");

        CineVerseServer server = new CineVerseServer(port);
        try {
            server.start();
        } catch (IOException ex) {
            System.err.println("[CineVerse] Failed to start server on port " + port + ": " + ex.getMessage());
            System.exit(1);
            return;
        }

        // Ensure clean shutdown on Ctrl+C or IDE Stop button
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n[CineVerse] Shutting down server...");
            server.stop();
        }, "cineverse-shutdown"));

        String url = server.getBaseUrl();
        printStartupBanner(url);

        if (openBrowser) {
            tryOpenBrowser(url);
        }
    }

    private static int parsePort(String[] args, int fallback) {
        for (int i = 0; i < args.length - 1; i++) {
            if ("--port".equals(args[i])) {
                try {
                    return Integer.parseInt(args[i + 1]);
                } catch (NumberFormatException ex) {
                    System.err.println("[CineVerse] Invalid --port value '" + args[i + 1] + "', using " + fallback);
                }
            }
        }
        return fallback;
    }

    private static boolean hasFlag(String[] args, String flag) {
        for (String arg : args) {
            if (flag.equalsIgnoreCase(arg)) {
                return true;
            }
        }
        return false;
    }

    private static void printStartupBanner(String url) {
        System.out.println("============================================================");
        System.out.println("  CineVerse — Movie Ticket Booking & Theater Management");
        System.out.println("  Booking & Ticket Management Ready");
        System.out.println("  Web UI : " + url);
        System.out.println("  Health : " + url + "/api/health");
        System.out.println("  Press Ctrl+C (or Stop in IDE) to exit.");
        System.out.println("============================================================");
    }

    private static void tryOpenBrowser(String url) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI.create(url));
            }
        } catch (Exception ex) {
            // Non-fatal in headless or restricted environments; user can open the printed URL manually.
            System.out.println("[CineVerse] Open manually in your browser: " + url);
        }
    }
}
