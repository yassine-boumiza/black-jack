import javafx.scene.layout.StackPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.layout.Pane;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
public class VideoManager {
    private MediaPlayer mediaPlayer;
    private MediaView mediaView;
    private Pane root;

    public VideoManager(Pane root) {
        this.root = root;
    }





    public void playVideo(String videoPath, Runnable onFinished) {
        // Stop any current video
        stopVideo();

        try {
            Media media = new Media(getClass().getResource(videoPath).toExternalForm());
            mediaPlayer = new MediaPlayer(media);
            mediaView = new MediaView(mediaPlayer);

            // Fit to screen
            mediaView.setFitWidth(1408);
            mediaView.setFitHeight(768);
            mediaView.setPreserveRatio(true);

            root.getChildren().add(mediaView);
            mediaView.toFront();

            final boolean[] completed = {false};

            // Error handler
            mediaPlayer.setOnError(() -> {
                System.err.println("Video error: " + mediaPlayer.getError());
                if (!completed[0]) {
                    completed[0] = true;
                    stopVideo();
                    if (onFinished != null) {
                        onFinished.run();
                    }
                }
            });

            // Normal end
            mediaPlayer.setOnEndOfMedia(() -> {
                if (!completed[0]) {
                    completed[0] = true;
                    stopVideo();
                    if (onFinished != null) {
                        onFinished.run();
                    }
                }
            });

            // Timeout fallback (5 seconds)
            PauseTransition timeout = new PauseTransition(Duration.seconds(5));
            timeout.setOnFinished(e -> {
                if (!completed[0] && mediaPlayer != null && mediaPlayer.getStatus() != MediaPlayer.Status.PLAYING) {
                    System.err.println("Video timeout: " + videoPath);
                    completed[0] = true;
                    stopVideo();
                    if (onFinished != null) {
                        onFinished.run();
                    }
                }
            });

            // Play when ready
            mediaPlayer.setOnReady(() -> {
                timeout.stop();
                mediaPlayer.play();
            });

            timeout.play();

        } catch (Exception e) {
            System.err.println("Error loading video: " + videoPath + " - " + e.getMessage());
            if (onFinished != null) {
                onFinished.run();
            }
        }
    }

    public void stopVideo() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }
        if (mediaView != null) {
            root.getChildren().remove(mediaView);
            mediaView = null;
        }
    }

    public boolean isPlaying() {
        return mediaPlayer != null && mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING;
    }
}