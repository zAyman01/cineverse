package com.cineverse.desktop;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The window of the application. It fills the screen, and F11 also hides its title bar. It shows a
 * loading screen first and then the pages of the embedded server in a {@link PageView}.
 */
public class DesktopApp extends Application {

    private static final String TITLE = "CineVerse";
    private static final double WIDTH = 1280;
    private static final double HEIGHT = 860;
    private static final double MIN_WIDTH = 480;
    private static final double MIN_HEIGHT = 600;
    private static final Duration TIME_TO_DRAW = Duration.millis(100);

    /** Finished when the first page can be shown. Static, because JavaFX creates the application itself. */
    private static CompletableFuture<Void> moviesLoaded;

    /** Called by JavaFX. Use {@link #open(String, CompletableFuture)} to show the window. */
    public DesktopApp() {
    }

    /**
     * Opens the window and waits until the user has closed every window. The window appears at once
     * and shows a loading screen until the movies are there.
     *
     * @param serverUrl address of the embedded server
     * @param loading   finishes when the movies are loaded
     */
    public static void open(String serverUrl, CompletableFuture<Void> loading) {
        moviesLoaded = loading;
        // JavaFX warns when it is started without Java modules. The application works the same without them.
        Logger.getLogger("javafx").setLevel(Level.SEVERE);
        // With HTTP/2, the page view needs up to 16 seconds for a poster that takes one second without it.
        System.setProperty("com.sun.webkit.useHTTP2Loader", "false");
        launch(DesktopApp.class, serverUrl);
    }

    /**
     * Called by JavaFX when the first window can be shown.
     *
     * @param window first window
     */
    @Override
    public void start(Stage window) {
        window.setMaximized(true);
        showWindow(window, createLoadingScreen());

        // Creating the first page view takes seconds, so the loading screen must be drawn before it.
        PauseTransition pause = new PauseTransition(TIME_TO_DRAW);
        pause.setOnFinished(event -> showFirstPage(window));
        pause.play();
    }

    private void showFirstPage(Stage window) {
        PageView pages = new PageView(window);
        String serverUrl = getParameters().getRaw().get(0);
        moviesLoaded.thenRun(() -> Platform.runLater(() -> {
            pages.load(serverUrl);
            window.getScene().setRoot(pages);
        }));
    }

    /**
     * Gives a window its title, icon, size and content, and shows it.
     *
     * @param window  window that is not visible yet
     * @param content what the window shows
     */
    static void showWindow(Stage window, Parent content) {
        window.setTitle(TITLE);
        window.getIcons().add(new Image(DesktopApp.class.getResourceAsStream("/web/app-icon.png")));
        window.setMinWidth(MIN_WIDTH);
        window.setMinHeight(MIN_HEIGHT);
        window.setScene(new Scene(content, WIDTH, HEIGHT));
        window.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.F11) {
                window.setFullScreen(!window.isFullScreen());
            }
        });
        window.show();
    }

    private static Parent createLoadingScreen() {
        Label title = new Label(TITLE);
        title.getStyleClass().add("title");
        VBox screen = new VBox(title, new Label("Loading the current movies"));
        screen.getStyleClass().add("loading-screen");
        screen.getStylesheets().add(DesktopApp.class.getResource("/desktop/desktop.css").toExternalForm());
        return screen;
    }
}
