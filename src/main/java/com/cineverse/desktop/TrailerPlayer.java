package com.cineverse.desktop;

import javafx.beans.binding.Bindings;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Slider;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaPlayer.Status;
import javafx.scene.media.MediaView;
import javafx.scene.shape.SVGPath;
import javafx.util.Duration;

/**
 * Plays a trailer over the whole window. It uses the JavaFX player, because a video inside a page
 * of the desktop window does not report its time any more after the user has skipped.
 *
 * <p>The look is defined in {@code src/main/resources/desktop/desktop.css}.
 */
final class TrailerPlayer extends BorderPane {

    private static final String PLAY_ICON = "M7 4.5v15l12-7.5z";
    private static final String PAUSE_ICON = "M6 5h4v14H6zM14 5h4v14h-4z";
    private static final String SOUND_ICON =
            "M3 9v6h4l5 4V5L7 9zM14 8.5v7a4 4 0 0 0 0-7zM14 4v2a6.5 6.5 0 0 1 0 12v2a8.5 8.5 0 0 0 0-16z";
    private static final String MUTED_ICON =
            "M3 9v6h4l5 4V5L7 9z"
                    + "M15 8l-1.4 1.4 2.6 2.6-2.6 2.6L15 16l2.6-2.6 2.6 2.6 1.4-1.4-2.6-2.6 2.6-2.6L20.2 8l-2.6 2.6z";
    private static final String FULL_SCREEN_ICON =
            "M4 4h6v2H6v4H4zM14 4h6v6h-2V6h-4zM4 14h2v4h4v2H4zM18 14h2v6h-6v-2h4z";

    private static final String LOADING = "Loading the trailer";
    private static final double SKIP_SECONDS = 10;
    /** Smaller changes of the position slider come from the playing trailer and not from the user. */
    private static final double SMALLEST_SKIP_SECONDS = 1;
    private static final double VOLUME_WIDTH = 110;
    /** iTunes stores trailers narrower than they must be shown, and JavaFX does not correct it. */
    private static final double PIXEL_SHAPE = 4.0 / 3;

    private final String trailerUrl;
    private final MediaView screen = new MediaView();
    /** Width of the picture divided by its height. */
    private final DoubleProperty shape = new SimpleDoubleProperty(16.0 / 9);
    private final Label message = new Label();
    private final Label time = new Label();
    private final Slider position = new Slider();
    private final Slider volume = new Slider(0, 1, 1);
    private final Button playButton = new Button();
    private final Button soundButton = new Button();
    private MediaPlayer player;
    private boolean secondAttempt;

    /**
     * Creates the player and starts the trailer.
     *
     * @param title            title of the movie
     * @param trailerUrl       web address of the trailer
     * @param close            removes this player from the window
     * @param toggleFullScreen switches the window between full screen and its normal size
     */
    TrailerPlayer(String title, String trailerUrl, Runnable close, Runnable toggleFullScreen) {
        this.trailerUrl = trailerUrl;
        getStyleClass().add("trailer-player");
        getStylesheets().add(TrailerPlayer.class.getResource("/desktop/desktop.css").toExternalForm());
        setTop(createHeader(title, close));
        setCenter(createScreen());
        setBottom(createControls(toggleFullScreen));
        startTrailer();
    }

    /** Stops the trailer and its download. */
    void stop() {
        player.dispose();
    }

    /** Puts the keyboard on the play button, so the space bar pauses and continues. */
    void focusPlayButton() {
        playButton.requestFocus();
    }

    // ---------- Layout ----------

    private static Node createHeader(String title, Runnable close) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("title");
        Button closeButton = new Button("Close");
        closeButton.getStyleClass().add("close-button");
        closeButton.setCancelButton(true);
        closeButton.setOnAction(event -> close.run());
        HBox header = new HBox(titleLabel, stretch(new Region()), closeButton);
        header.getStyleClass().add("player-bar");
        return header;
    }

    private Node createScreen() {
        message.getStyleClass().add("message");
        message.visibleProperty().bind(message.textProperty().isNotEmpty());
        StackPane area = new StackPane(screen, message);
        // Without a minimum of zero, a large video would push the controls out of the window.
        area.setMinSize(0, 0);
        screen.setPreserveRatio(false);
        screen.fitWidthProperty().bind(Bindings.min(area.widthProperty(), area.heightProperty().multiply(shape)));
        screen.fitHeightProperty().bind(screen.fitWidthProperty().divide(shape));
        area.setOnMouseClicked(event -> togglePlay());
        return area;
    }

    private Node createControls(Runnable toggleFullScreen) {
        playButton.getStyleClass().add("play-button");
        playButton.setOnAction(event -> togglePlay());
        soundButton.setOnAction(event -> player.setMute(!player.isMute()));
        Button fullScreenButton = new Button();
        setIcon(fullScreenButton, FULL_SCREEN_ICON, "Full screen");
        fullScreenButton.setOnAction(event -> toggleFullScreen.run());

        position.setBlockIncrement(SKIP_SECONDS);
        position.setAccessibleText("Position");
        position.valueProperty().addListener((value, before, now) -> skipTo(now.doubleValue()));
        volume.setAccessibleText("Volume");
        Region volumeBar = withFilledTrack(volume);
        volumeBar.setPrefWidth(VOLUME_WIDTH);

        HBox controls = new HBox(
                playButton, stretch(withFilledTrack(position)), time, soundButton, volumeBar, fullScreenButton);
        controls.getStyleClass().add("player-bar");
        return controls;
    }

    private static Node stretch(Node node) {
        HBox.setHgrow(node, Priority.ALWAYS);
        return node;
    }

    /** JavaFX sliders cannot color the part before the handle, so a progress bar behind the slider does. */
    private static Region withFilledTrack(Slider slider) {
        ProgressBar track = new ProgressBar();
        track.setMaxWidth(Double.MAX_VALUE);
        track.progressProperty().bind(Bindings.createDoubleBinding(
                () -> slider.getValue() / slider.getMax(), slider.valueProperty(), slider.maxProperty()));
        StackPane bar = new StackPane(track, slider);
        bar.setAlignment(Pos.CENTER);
        return bar;
    }

    private static void setIcon(Button button, String path, String label) {
        SVGPath icon = new SVGPath();
        icon.setContent(path);
        icon.getStyleClass().add("icon");
        button.setGraphic(icon);
        button.setTooltip(new Tooltip(label));
        button.setAccessibleText(label);
    }

    // ---------- Playing ----------

    private void startTrailer() {
        message.setText(LOADING);
        player = new MediaPlayer(new Media(trailerUrl));
        player.setOnReady(this::showReadyTrailer);
        player.setOnEndOfMedia(this::rewind);
        player.setOnError(this::retryOnce);
        player.statusProperty().addListener((status, before, now) -> showStatus(now));
        player.currentTimeProperty().addListener((value, before, now) -> showTime(now));
        player.muteProperty().addListener((value, before, now) -> showSound(now));
        player.volumeProperty().bind(volume.valueProperty());
        screen.setMediaPlayer(player);
        showStatus(player.getStatus());
        showSound(false);
        player.play();
    }

    private void showReadyTrailer() {
        Media trailer = player.getMedia();
        shape.set(PIXEL_SHAPE * trailer.getWidth() / trailer.getHeight());
        position.setMax(trailer.getDuration().toSeconds());
        showTime(player.getCurrentTime());
    }

    /** Slow connections sometimes make JavaFX reject a good trailer, and a second attempt then works. */
    private void retryOnce() {
        player.dispose();
        if (secondAttempt) {
            message.setText("The trailer cannot be played. Please check your internet connection.");
        } else {
            secondAttempt = true;
            startTrailer();
        }
    }

    private void togglePlay() {
        if (isRunning(player.getStatus())) {
            player.pause();
        } else {
            player.play();
        }
    }

    private void rewind() {
        player.pause();
        player.seek(Duration.ZERO);
    }

    private void skipTo(double seconds) {
        if (Math.abs(seconds - player.getCurrentTime().toSeconds()) >= SMALLEST_SKIP_SECONDS) {
            player.seek(Duration.seconds(seconds));
        }
    }

    private void showStatus(Status status) {
        if (status != null) {
            message.setText(status == Status.STALLED ? LOADING : "");
        }
        if (isRunning(status)) {
            setIcon(playButton, PAUSE_ICON, "Pause");
        } else {
            setIcon(playButton, PLAY_ICON, "Play");
        }
    }

    /** A stalled trailer waits for its download and then continues without the user. */
    private static boolean isRunning(Status status) {
        return status == Status.PLAYING || status == Status.STALLED;
    }

    private void showTime(Duration now) {
        position.setValue(now.toSeconds());
        time.setText(format(now.toSeconds()) + " / " + format(position.getMax()));
    }

    private void showSound(boolean muted) {
        setIcon(soundButton, muted ? MUTED_ICON : SOUND_ICON, muted ? "Turn sound on" : "Turn sound off");
    }

    /** Formats seconds as minutes and seconds, such as {@code 2:05}. */
    private static String format(double seconds) {
        return String.format("%d:%02d", (int) seconds / 60, (int) seconds % 60);
    }
}
