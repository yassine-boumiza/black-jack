import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import java.io.File;
import java.util.Scanner;

public class MainFX extends Application {

    private SoundManager sound;

    @Override
    public void start(Stage stage) {
        // load custom font
        Font.loadFont(getClass().getResourceAsStream("/fonts/jojos-bizarre-adventure.ttf"), 20);

        final int WIDTH = 1408;
        final int HEIGHT = 768;

        // Background
        Image bg = new Image(getClass().getResource("/menu.png").toExternalForm());
        ImageView bgView = new ImageView(bg);
        bgView.setFitWidth(WIDTH);
        bgView.setFitHeight(HEIGHT);
        bgView.setPreserveRatio(false);

        sound = new SoundManager();
        sound.playMenuMusic();

        // Load high scores
        int challengeHighScore = loadHighScore("challenge_highscore.txt");

        // Create buttons
        Button challengeBtn = createStyledButton("CHALLENGE MODE", "#00ff00");
        Button storyBtn = createStyledButton("STORY MODE", "#ff4444");
        Button howToBtn = createStyledButton("HOW TO PLAY", "#ffcc00");

        // Position buttons
        challengeBtn.setLayoutX(50);
        challengeBtn.setLayoutY(50);
        storyBtn.setLayoutX(50);
        storyBtn.setLayoutY(130);
        howToBtn.setLayoutX(50);
        howToBtn.setLayoutY(210);

        // High score label
        Label challengeScoreLabel = new Label("HIGH SCORE: $" + challengeHighScore);
        challengeScoreLabel.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 14px; -fx-text-fill: #00ff00;");
        challengeScoreLabel.setLayoutX(50);
        challengeScoreLabel.setLayoutY(700);

        // Button actions
        challengeBtn.setOnAction(e -> startGame(stage, "challenge"));
        storyBtn.setOnAction(e -> startGame(stage, "story"));
        howToBtn.setOnAction(e -> showHowToPlay());

        // Setup scene
        Pane root = new Pane();
        root.getChildren().addAll(bgView, challengeBtn, storyBtn, howToBtn, challengeScoreLabel);

        Scene scene = new Scene(root, WIDTH, HEIGHT);
        scene.getStylesheets().add("https://fonts.googleapis.com/css2?family=Press+Start+2P&display=swap");

        stage.setTitle("Blackjack");
        stage.setScene(scene);
        stage.setWidth(WIDTH);
        stage.setHeight(HEIGHT);
        stage.setResizable(false);
        stage.show();

        // F11 fullscreen toggle
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.F11) {
                stage.setFullScreen(!stage.isFullScreen());
            }
        });
    }

    private Button createStyledButton(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 14px; -fx-padding: 12 25; " +
                "-fx-background-color: #000000; -fx-text-fill: " + color + "; " +
                "-fx-border-color: " + color + "; -fx-border-width: 2; " +
                "-fx-border-style: solid; -fx-effect: dropshadow(gaussian, " + color + ", 3, 0.3, 2, 2);");

        // Hover animation
        btn.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), btn);
            st.setToX(1.1);
            st.setToY(1.1);
            st.play();
            btn.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 14px; -fx-padding: 12 25; " +
                    "-fx-background-color: " + color + "; -fx-text-fill: #000000; " +
                    "-fx-border-color: " + color + "; -fx-border-width: 2;");
        });

        btn.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), btn);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
            btn.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 14px; -fx-padding: 12 25; " +
                    "-fx-background-color: #000000; -fx-text-fill: " + color + "; " +
                    "-fx-border-color: " + color + "; -fx-border-width: 2; " +
                    "-fx-border-style: solid; -fx-effect: dropshadow(gaussian, " + color + ", 3, 0.3, 2, 2);");
        });

        return btn;
    }

    private void startGame(Stage stage, String mode) {
        sound.stopMenuMusic();
        sound.playImmediateSound("/startClick.wav");
        sound.playSound("/announce.wav");

        PauseTransition wait = new PauseTransition(Duration.seconds(3));
        wait.setOnFinished(e -> {
            Game game = new Game();

            if (mode.equals("challenge")) {
                GameUI gameUI = new GameUI(stage, game);
                gameUI.playSitAnimation();
                PauseTransition delay = new PauseTransition(Duration.seconds(1.7));
                delay.setOnFinished(d -> gameUI.playWaitAnimation());
                delay.play();
                stage.setScene(gameUI.getScene());
            } else {
                GameUIStory gameUIStory = new GameUIStory(stage, game);
                gameUIStory.playSitAnimation();
                PauseTransition delay = new PauseTransition(Duration.seconds(1.7));
                delay.setOnFinished(d -> gameUIStory.playWaitAnimation());
                delay.play();
                stage.setScene(gameUIStory.getScene());
            }
        });
        wait.play();
    }

    private int loadHighScore(String filename) {
        try {
            File file = new File(filename);
            if (file.exists()) {
                Scanner scanner = new Scanner(file);
                int score = scanner.nextInt();
                scanner.close();
                return score;
            }
        } catch (Exception e) {}
        return 0;
    }

    private void showHowToPlay() {
        Stage helpStage = new Stage();
        helpStage.setTitle("HOW TO PLAY");
        helpStage.setWidth(600);
        helpStage.setHeight(500);

        TextArea textArea = new TextArea(getHowToPlayText());
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 12px; -fx-background-color: #000000; -fx-text-fill: #00ff00;");

        Scene scene = new Scene(textArea);
        helpStage.setScene(scene);
        helpStage.show();
    }

    private String getHowToPlayText() {
        return "> HOW TO PLAY - DARBY'S BLACKJACK\n\n" +
                "> OBJECTIVE\n" +
                "  Take all of Darby's 5 Soul Chips!\n\n" +
                "> BASIC RULES\n" +
                "  - Get as close to 21 as possible\n" +
                "  - Face cards (J,Q,K) = 10 points\n" +
                "  - Ace = 1 or 11 points\n" +
                "  - Number cards = face value\n\n" +
                "> CONTROLS\n" +
                "  - HIT: Take another card\n" +
                "  - STAND: Keep your hand\n" +
                "  - ZA WARUDO: See next card (once)\n" +
                "  - ALL IN: Bet all money (high risk!)\n\n" +
                "> SOUL CHIPS\n" +
                "  - Win = Take 1 chip\n" +
                "  - Blackjack/5 cards = Take 2 chips!\n" +
                "  - Lose = Darby takes 1 chip\n" +
                "  - First to 0 chips loses!\n\n" +
                "> Good luck  >:)";
    }

    public static void main(String[] args) {
        launch();
    }
}