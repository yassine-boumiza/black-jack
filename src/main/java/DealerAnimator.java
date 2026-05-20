import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.util.Duration;
import java.util.ArrayList;
import java.util.List;

public class DealerAnimator {
    private ImageView dealerImageView;
    private Timeline dealerTimeline;
    private List<Image> currentFrames = new ArrayList<>();
    private Pane root;
    private boolean isVisible = true;
    private boolean initialized = false;

    public DealerAnimator(Pane root) {
        this.root = root;
        createDealerImageView();
    }
    public void checkIfExists() {
        if (dealerImageView == null) {
            System.out.println("DEALER IS NULL - NOT IN SCENE");
        } else if (!root.getChildren().contains(dealerImageView)) {
            System.out.println("DEALER EXIST BUT NOT IN ROOT CHILDREN");
        } else {
            System.out.println("DEALER IS VISIBLE AND IN SCENE at X:" + dealerImageView.getLayoutX() + " Y:" + dealerImageView.getLayoutY());
            dealerImageView.setVisible(true);
            dealerImageView.toFront();
        }
    }
    public void bringToFront() {
        if (dealerImageView != null) {
            dealerImageView.toFront();
        }
    }
    private void createDealerImageView() {
        dealerImageView = new ImageView();
        dealerImageView.setFitHeight(450);
        dealerImageView.setPreserveRatio(true);
        dealerImageView.setLayoutX(320);
        dealerImageView.setLayoutY(44);
        dealerImageView.setUserData("dealer");
        initialized = true;
        root.getChildren().add(dealerImageView);
    }
    public void playAnimation(String animationName, int frameCount, double durationSeconds, boolean loop) {
        if (!initialized) {
            createDealerImageView();
        }

        if (dealerTimeline != null) {
            dealerTimeline.stop();
        }

        currentFrames.clear();
        for (int i = 1; i <= frameCount; i++) {
            String path = "/dealer_" + animationName + "_" + i + ".png";
            try {
                Image frame = new Image(getClass().getResource(path).toExternalForm());
                currentFrames.add(frame);
            } catch (Exception e) {
                System.out.println("Missing frame: " + path);
            }
        }

        if (currentFrames.isEmpty()) return;

        dealerImageView.setImage(currentFrames.get(0));
        dealerImageView.setVisible(true);

        double frameTime = durationSeconds / frameCount;
        int[] currentFrame = {0};

        dealerTimeline = new Timeline(
                new KeyFrame(Duration.seconds(frameTime), e -> {
                    currentFrame[0] = (currentFrame[0] + 1) % frameCount;
                    dealerImageView.setImage(currentFrames.get(currentFrame[0]));
                })
        );

        if (loop) {
            dealerTimeline.setCycleCount(Timeline.INDEFINITE);
            dealerTimeline.play();
        } else {
            dealerTimeline.setCycleCount(frameCount);
            dealerTimeline.setOnFinished(e -> {
                playAnimation("wait", 4, 1, true);
            });
            dealerTimeline.play();
        }
    }

    public void stopAnimation() {
        if (dealerTimeline != null) {
            dealerTimeline.stop();
        }
    }

    public void hide() {
        isVisible = false;
        if (dealerImageView != null) {
            dealerImageView.setVisible(false);
        }
    }

    public void show() {
        isVisible = true;
        if (dealerImageView != null) {
            dealerImageView.setVisible(true);
        }
    }

    public void hideDealer() {
        if (dealerImageView != null) {
            dealerImageView.setVisible(false);
        }
    }

    public void showDealer() {
        if (dealerImageView != null) {
            dealerImageView.setVisible(true);
        }
    }
    public void removeDealer() {
        if (dealerImageView != null) {
            root.getChildren().remove(dealerImageView);
            dealerImageView = null;
        }
        if (dealerTimeline != null) {
            dealerTimeline.stop();
            dealerTimeline = null;
        }
        initialized = false;
    }
}