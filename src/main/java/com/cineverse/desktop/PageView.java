package com.cineverse.desktop;

import javafx.concurrent.Worker;
import javafx.print.PrinterJob;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.StackPane;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import netscape.javascript.JSObject;

/**
 * Shows the pages of the embedded server in a window, and does what a page cannot do alone: asking
 * a question, opening a second window, printing and playing a trailer.
 */
final class PageView extends StackPane {

    private final Stage window;
    private final WebView page = new WebView();
    private final WebEngine engine = page.getEngine();
    /** Kept in a field, because JavaScript does not keep Java objects alive. */
    private final PageBridge bridge = new PageBridge();

    /**
     * Creates the view. Call {@link #load(String)} to show a page.
     *
     * @param window window that contains the view
     */
    PageView(Stage window) {
        this.window = window;
        getChildren().add(page);
        page.setContextMenuEnabled(false);
        engine.setConfirmHandler(this::askUser);
        engine.setCreatePopupHandler(features -> openSecondWindow());
        engine.getLoadWorker().stateProperty().addListener((state, before, now) -> {
            if (now == Worker.State.SUCCEEDED) {
                connectBridge();
            }
        });
        // Leaving the page ends its live connection to the server.
        window.setOnHidden(event -> engine.load(null));
    }

    /**
     * Shows a page.
     *
     * @param url address of the page
     */
    void load(String url) {
        engine.load(url);
    }

    private static WebEngine openSecondWindow() {
        Stage secondWindow = new Stage();
        PageView pages = new PageView(secondWindow);
        DesktopApp.showWindow(secondWindow, pages);
        return pages.engine;
    }

    private boolean askUser(String question) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, question, ButtonType.YES, ButtonType.NO);
        alert.initOwner(window);
        alert.setTitle(window.getTitle());
        alert.setHeaderText(null);
        return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    /** Gives the page the object {@code desktop}. A normal browser does not have it. */
    private void connectBridge() {
        JSObject pageWindow = (JSObject) engine.executeScript("window");
        pageWindow.setMember("desktop", bridge);
        // JavaFX ignores window.print(), so the page gets a version that works.
        engine.executeScript("window.print = () => desktop.print()");
    }

    private void showTrailer(String title, String trailerUrl) {
        TrailerPlayer player = new TrailerPlayer(title, trailerUrl,
                this::closeTrailer, () -> window.setFullScreen(!window.isFullScreen()));
        page.setDisable(true);
        getChildren().add(player);
        player.focusPlayButton();
    }

    private void closeTrailer() {
        TrailerPlayer player = (TrailerPlayer) getChildren().remove(1);
        player.stop();
        page.setDisable(false);
        page.requestFocus();
    }

    /** The methods a page can call. Public, because JavaScript can only call public classes. */
    public final class PageBridge {

        private PageBridge() {
        }

        /** Lets the user choose a printer and prints the page. */
        public void print() {
            PrinterJob job = PrinterJob.createPrinterJob();
            if (job != null && job.showPrintDialog(window)) {
                engine.print(job);
                job.endJob();
            }
        }

        /**
         * Plays a trailer over the page.
         *
         * @param title      title of the movie
         * @param trailerUrl web address of the trailer
         */
        public void playTrailer(String title, String trailerUrl) {
            showTrailer(title, trailerUrl);
        }
    }
}
