import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

public class ChipManager {
    private ImageView[] chipViews = new ImageView[3];
    private int chipsRemaining = 3;
    private Pane root;

    public ChipManager(Pane root) {
        this.root = root;
        createChips();
    }

    private void createChips() {
        for (int i = 0; i < 3; i++) {
            Image chipImage = new Image(getClass().getResourceAsStream("/chip" + (i+1) + ".png"));
            chipViews[i] = new ImageView(chipImage);
            chipViews[i].setFitWidth(50);
            chipViews[i].setPreserveRatio(true);
            chipViews[i].setLayoutX(1200 + (i * 60));
            chipViews[i].setLayoutY(30);
            root.getChildren().add(chipViews[i]);
        }
    }

    public void removeChip() {
        if (chipsRemaining > 0) {
            chipsRemaining--;
            chipViews[chipsRemaining].setVisible(false);
        }
    }

    public int getChipsRemaining() {
        return chipsRemaining;
    }

    public boolean allChipsRemoved() {
        return chipsRemaining == 0;
    }
}