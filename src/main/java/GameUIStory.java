import javafx.animation.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.Pane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.Random;

public class GameUIStory {

    private String[] timeStopBackgrounds = {"/backgroundTimeStop.png", "/backgroundTimeStop2.png"};
    private boolean heartbeatPlayed = false;
    private VideoManager videoManager;
    private int previousPlayerSouls = 5;
    private int previousDarbySouls = 5;
    private DealerAnimator dealerAnimator;
    private SoundManager sound = new SoundManager();
    private Random rand = new Random();
    private Game game;
    private Pane root;
    private Scene scene;
    private boolean isInRound = false;
    private boolean dangerZoneActive = false;
    private boolean hideDealerCard = true;
    private boolean canUseTimeStop = true;
    private boolean canUseAllIn = true;
    private boolean wasAllIn = false;
    private boolean musicChanged = false;
    private boolean specialGifShown = false;
    private boolean hasPlayedChipStolenVideo = false;
    private boolean hasPlayedFinalShowdown = false;
    private int winStreak = 0;
    private int playerSouls = 5;
    private int darbySouls = 5;
    private int currentBgIndex = 0;
    private String lastBg;
    // CASINO BUTTON STYLE
    private String getGameButtonStyle() {
        return "-fx-font-family: 'Press Start 2P'; " +
                "-fx-font-size: 14px; " +
                "-fx-font-weight: bold; " +
                "-fx-padding: 10 25; " +
                "-fx-background-color: linear-gradient(to bottom, #ffd700, #b8860b); " +
                "-fx-border-color: #8b0000; " +
                "-fx-border-width: 2; " +
                "-fx-text-fill: #8b0000; " +
                "-fx-effect: dropshadow(gaussian, #000000, 5, 0.5, 2, 2);";
    }
    private String getSoulReward(int percent) {
        if (percent >= 61) return "+3 / -2";
        if (percent >= 31) return "+2 / -1";
        if (percent >= 10) return "+1 / 0";
        return "0 / 0";
    }
    // VEGAS BET INPUT STYLE
    private String getBetFieldStyle() {
        return "-fx-font-family: 'Press Start 2P'; " +
                "-fx-font-size: 14px; " +
                "-fx-background-color: #1a1a1a; " +
                "-fx-border-color: #ffd700; " +
                "-fx-border-width: 2; " +
                "-fx-padding: 8 12; " +
                "-fx-text-fill: #ffd700; " +
                "-fx-effect: innershadow(gaussian, #ffd700, 3, 0.5, 0, 0);";
    }
    // Arrays
    private String[] normalBackgrounds = {"/background.png", "/background2.png"};
    private String[] dangerBackgrounds = {"/dangerZone_5.png", "/dangerZone2.png"};
    private final String[] shuffleGifs = {"/shuffle2.gif", "/shuffle.gif", "/shuffle3.gif","/shuffle4.gif","/shuffle5.gif"};
    private String[] winGifs = {"/you_win.gif", "/you_win2.gif"};
    //darby face
    private ImageView darbyFace;

    // UI Components
    private ImageView currentBg;
    private TextField betInput;
    private Button confirmBetBtn, hitBtn, standBtn, timeStopBtn, nextRoundBtn, allInBtn;
    private Label moneyLabel, playerScoreLabel, dealerScoreLabel;
    private ImageView[] playerChipImages = new ImageView[5];
    private ImageView[] darbyChipImages = new ImageView[5];

    // Card positions
    private final double DEALER_Y = 50, DEALER_START_X = 450;
    private final double PLAYER_Y = 550, PLAYER_START_X = 600;
    private final double OFFSET = 45;

    // Game state
    private Card revealedCard;

    //CONSTRUCTOR
    public GameUIStory(Stage stage, Game game) {
        this.game = game;
        root = new Pane();
        videoManager = new VideoManager(root);
        sound.playNormalMusic();
        dealerAnimator = new DealerAnimator(root);

        // Load arcade font
        Font.loadFont(getClass().getResourceAsStream("/fonts/PressStart2P.ttf"), 14);

        createUI();
        selectRandomBackground();
        showBetUI();

        scene = new Scene(root, 1408, 768);
    }

    public Scene getScene() { return scene; }

    // ==================== UI CREATION ====================
    private void createUI() {



        // Darby's Souls (Top Right)
        Label darbyLabel = new Label("DARBY'S SOULS");
        darbyLabel.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 12px; -fx-text-fill: #ff3366; -fx-effect: dropshadow(gaussian, #ff0000, 3, 0.5, 0, 0);");
        darbyLabel.setLayoutX(1100);
        darbyLabel.setLayoutY(30);
        root.getChildren().add(darbyLabel);



        for (int i = 0; i < 5; i++) {
            darbyChipImages[i] = new ImageView(new Image(getClass().getResourceAsStream("/chip2.png")));
            darbyChipImages[i].setFitWidth(35);
            darbyChipImages[i].setFitHeight(35);
            darbyChipImages[i].setLayoutX(1100 + i * 38);
            darbyChipImages[i].setLayoutY(50);
            darbyChipImages[i].setVisible(true);
            root.getChildren().add(darbyChipImages[i]);
        }

        // Player's Souls (Top Left)
        Label playerLabel = new Label("YOUR SOULS");
        playerLabel.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 12px; -fx-text-fill: #ffd700; -fx-effect: dropshadow(gaussian, #ffaa00, 3, 0.5, 0, 0);");        playerLabel.setLayoutX(30);
        playerLabel.setLayoutY(30);
        root.getChildren().add(playerLabel);

        for (int i = 0; i < 5; i++) {
            playerChipImages[i] = new ImageView(new Image(getClass().getResourceAsStream("/chip" + (i+1) + ".png")));
            playerChipImages[i].setFitWidth(35);
            playerChipImages[i].setFitHeight(35);
            playerChipImages[i].setLayoutX(30 + i * 38);
            playerChipImages[i].setLayoutY(50);
            playerChipImages[i].setVisible(true);
            root.getChildren().add(playerChipImages[i]);
        }

        previousPlayerSouls = playerSouls;
        previousDarbySouls = darbySouls;
        // Money
        moneyLabel = new Label();
        moneyLabel.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 16px; -fx-text-fill: #ffd700; -fx-effect: dropshadow(gaussian, #b8860b, 3, 0.5, 1, 1);");
        moneyLabel.setLayoutX(30);
        moneyLabel.setLayoutY(100);
        root.getChildren().add(moneyLabel);

// Solid black panel behind Scores (Bottom Right)
        Rectangle scorePanel = new Rectangle(1050, 600, 280, 100);
        scorePanel.setFill(Color.BLACK);
        root.getChildren().add(scorePanel);



        dealerScoreLabel = new Label();
        playerScoreLabel = new Label();
        dealerScoreLabel.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 14px; -fx-text-fill: #ff3366;");
        playerScoreLabel.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 14px; -fx-text-fill: #00ffcc;");
        dealerScoreLabel.setLayoutX(1140);
        dealerScoreLabel.setLayoutY(640);
        playerScoreLabel.setLayoutX(1140);
        playerScoreLabel.setLayoutY(680);
        final int WIDTH = 1408;
        final int HEIGHT = 768;

// Solid black panel behind Player Souls (Top Left)
        Rectangle playerPanel = new Rectangle(20, 20, 220, 80);
        playerPanel.setFill(Color.BLACK);
        root.getChildren().add(playerPanel);

// Solid black panel behind Darby Souls (Top Right)
        Rectangle darbyPanel = new Rectangle(1090, 20, 280, 80);
        darbyPanel.setFill(Color.BLACK);
        root.getChildren().add(darbyPanel);
        // Bring player chips to front
        for (int i = 0; i < playerChipImages.length; i++) {
            playerChipImages[i].toFront();
        }
        playerLabel.toFront();




        // Darby Face Image - bursting out of panel (right side)
        darbyFace = new ImageView(new Image(getClass().getResourceAsStream("/darby_face.png")));
        darbyFace.setFitWidth(90);
        darbyFace.setFitHeight(84);
        darbyFace.setLayoutX(1300);
        darbyFace.setLayoutY(15);
        darbyFace.toFront();
        root.getChildren().add(darbyFace);


// Bring darby chips to front
        for (int i = 0; i < darbyChipImages.length; i++) {
            darbyChipImages[i].toFront();
        }
        darbyLabel.toFront();

        root.getChildren().addAll(dealerScoreLabel, playerScoreLabel);

        // Buttons
        hitBtn = createArcadeButton("HIT", 30, 570, "#00ff00");
        standBtn = createArcadeButton("STAND", 30, 510, "#ff4444");
        timeStopBtn = createArcadeButton("STOP TIME", 30, 450, "#800080");
        allInBtn = createArcadeButton("ALL IN", 30, 390, "#ff4444");

        timeStopBtn.setVisible(false);
        timeStopBtn.setOnAction(e -> activateTimeStop());
        allInBtn.setOnAction(e -> activateAllIn());

        hitBtn.setVisible(false);
        standBtn.setVisible(false);




        hitBtn.setOnAction(e -> {
            game.playerHit();
            renderHands();

            if (game.getCurrentBet() >= 10 && game.getPlayer().getValue() >= 18 && game.getPlayer().getValue() <= 21) {
                sound.playRandomSound("/scared1.wav", "/scared2.wav");
                dealerAnimator.playAnimation("good", 8, 0.5, false);
            }


            if (game.getPlayer().isBust()) endRound("You busted!");
        });

        standBtn.setOnAction(e -> {
            hideDealerCard = false;
            game.dealerTurn();
            game.resolveRound();
            renderHands();
            endRound(game.getWinner());
        });

        // Time Stop button - Purple glow
        timeStopBtn.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 12px; -fx-padding: 8 15; -fx-background-color: #4b0082; -fx-border-color: #9b59b6; -fx-border-width: 2; -fx-text-fill: #9b59b6; -fx-effect: dropshadow(gaussian, #9b59b6, 5, 0.5, 0, 0);");

        // ALL IN button - Red danger
        allInBtn.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 12px; -fx-padding: 8 15; -fx-background-color: #8b0000; -fx-border-color: #ff0000; -fx-border-width: 2; -fx-text-fill: #ff0000; -fx-effect: dropshadow(gaussian, #ff0000, 5, 0.5, 0, 0);");

        root.getChildren().addAll(hitBtn, standBtn, timeStopBtn, allInBtn);
    }

    private Button createArcadeButton(String text, double x, double y, String color) {
        Button btn = new Button(text);
        btn.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 12px; -fx-padding: 10 20; -fx-background-color: #000000; -fx-border-color: " + color + "; -fx-border-width: 2; -fx-text-fill: " + color + ";");
        btn.setLayoutX(x);
        btn.setLayoutY(y);
        return btn;
    }

    // ==================== BACKGROUND ====================
    private void setBackground(String path) {
        lastBg = path;
        Image bg = new Image(getClass().getResource(path).toExternalForm());
        ImageView newBg = new ImageView(bg);
        newBg.setFitWidth(1408);
        newBg.setFitHeight(768);
        if (currentBg != null) root.getChildren().remove(currentBg);
        currentBg = newBg;
        root.getChildren().add(0, currentBg);
        if (dealerAnimator != null) dealerAnimator.bringToFront();
    }

    private void selectRandomBackground() {
        currentBgIndex = rand.nextInt(normalBackgrounds.length);
        setBackground(normalBackgrounds[currentBgIndex]);
    }

    //change darby's face image
    private void setDarbyFace(String imageName) {
        try {
            Image newFace = new Image(getClass().getResourceAsStream("/" + imageName));
            darbyFace.setImage(newFace);
        } catch (Exception e) {
            System.out.println("Face image not found: " + imageName);
        }
    }

    // ==================== GAME FLOW ====================
    private void showBetUI() {
        updateMoney();
        setBackground(dangerZoneActive ? dangerBackgrounds[currentBgIndex] : normalBackgrounds[currentBgIndex]);
        dealerAnimator.bringToFront();

        betInput = new TextField();
        betInput.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 14px; -fx-background-color: #1a1a1a; -fx-border-color: #ffd700; -fx-border-width: 2; -fx-text-fill: #ffd700;");
        betInput.setLayoutX(580);
        betInput.setLayoutY(680);
        betInput.setPrefWidth(150);

        confirmBetBtn = new Button("BET");
        confirmBetBtn.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 12px; -fx-padding: 6 15; -fx-background-color: #000000; -fx-border-color: #ffd700; -fx-border-width: 2; -fx-text-fill: #ffd700;");
        confirmBetBtn.setLayoutX(750);
        confirmBetBtn.setLayoutY(680);

        // Update button text when bet changes
// Update button text when bet changes
        betInput.textProperty().addListener((obs, old, newVal) -> {
            try {
                int bet = Integer.parseInt(newVal);
                int percent = (int)((double)bet / game.getPlayerMoney() * 100);
                if (percent >= 51) confirmBetBtn.setText("BET (+2/-2)");
                else if (percent >= 21) confirmBetBtn.setText("BET (+1/-1)");
                else confirmBetBtn.setText("BET (0/0)");
            } catch (Exception e) {
                confirmBetBtn.setText("BET");
            }
        });


        confirmBetBtn.setOnAction(e -> handleBet());
        root.getChildren().addAll(betInput, confirmBetBtn);
    }

    private void handleBet() {
        try {
            int bet = Integer.parseInt(betInput.getText());
            if (bet > 0 && bet <= game.getPlayerMoney()) {
                if (bet >= 1000) {
                    PauseTransition wait = new PauseTransition(Duration.seconds(3));
                    wait.setOnFinished(ev -> {
                        sound.playSound("/good.wav");
                        dealerAnimator.playAnimation("good", 10, 1.5, false);
                    });
                    wait.play();
                } else {
                    sound.playRandomSound("/stand.wav", "/bet2.wav");
                }

                game.placeBet(bet);
                root.getChildren().removeAll(betInput, confirmBetBtn);

                playShuffleAnimation(() -> {
                    game.startGame();
                    timeStopBtn.setVisible(true);
                    timeStopBtn.setDisable(false);
                    hideDealerCard = true;
                    renderHands();
                    hitBtn.setVisible(true);
                    standBtn.setVisible(true);
                });
            } else {
                showInvalidBetMessage();
            }
        } catch (Exception ex) {
            showInvalidBetMessage();
        }
    }

    private void playShuffleAnimation(Runnable onFinished) {
        hideCards();
        dealerAnimator.hideDealer();
        hideTextLabels();
        setDarbyFace("yourTurn_face.png");

        int randomIndex = rand.nextInt(shuffleGifs.length);
        String shuffleGif = shuffleGifs[randomIndex];
        setBackground(shuffleGif);

        // Set different durations based on which GIF was chosen
        double waitTime = 3.0; // default
        if (shuffleGif.equals("/shuffle5.gif")) {
            waitTime = 1.4;
        }

        PauseTransition delay = new PauseTransition(Duration.seconds(waitTime));
        delay.setOnFinished(e -> {
            setBackground(dangerZoneActive ? dangerBackgrounds[currentBgIndex] : normalBackgrounds[currentBgIndex]);
            dealerAnimator.showDealer();
            sound.playImmediateSound("/go.wav");
            setDarbyFace("darby_face.png");

            showDramaticText("GO", 900, 150);
            dealerAnimator.playAnimation("card", 7, 1, false);
            showTextLabels();
            isInRound = true;
            if (game.getDealer() != null && game.getPlayer() != null) renderHands();
            if (onFinished != null) onFinished.run();
        });
        delay.play();
    }

    // ==================== RENDERING ====================
    private void renderHands() {
        if (game.getDealer() == null || game.getPlayer() == null) return;
        root.getChildren().removeIf(n -> n.getUserData() != null && !"dealer".equals(n.getUserData()));
        renderHand(game.getDealer(), true);
        renderHand(game.getPlayer(), false);
        updateScores();
        updateMoney();
    }

    private void renderHand(Hand hand, boolean isDealer) {
        if (hand == null || hand.getCards() == null) return;
        double y = isDealer ? DEALER_Y : PLAYER_Y;
        double startX = isDealer ? DEALER_START_X : PLAYER_START_X;
        int i = 0;
        for (Card card : hand.getCards()) {
            ImageView cardView;
            if (isDealer && hideDealerCard && i == 0) {
                cardView = new ImageView(new Image(getClass().getResource("/cards/back.png").toExternalForm()));
            } else {
                java.net.URL url = getClass().getResource(card.getImagePath());
                cardView = url == null ? new ImageView() : new ImageView(new Image(url.toExternalForm()));
            }
            double x = startX + i * OFFSET;
            cardView.setLayoutX(100);
            cardView.setLayoutY(384);
            cardView.setFitWidth(110);
            cardView.setPreserveRatio(true);
            cardView.setUserData(hand);
            root.getChildren().add(cardView);

            TranslateTransition tt = new TranslateTransition(Duration.millis(300), cardView);
            tt.setToX(x - cardView.getLayoutX());
            tt.setToY(y - cardView.getLayoutY());
            tt.play();
            i++;
        }
    }

    // ==================== UI UPDATES ====================
    private void updateMoney() { moneyLabel.setText("MONEY: $" + game.getPlayerMoney()); }

    private void updateScores() {
        playerScoreLabel.setText("PLAYER: " + game.getPlayer().getValue());
        if (!hideDealerCard) dealerScoreLabel.setText("DEALER: " + game.getDealer().getValue());
    }

    private void updateChipsDisplay() {
        for (int i = 0; i < 5; i++) {
            playerChipImages[i].setVisible(i < playerSouls);
            darbyChipImages[i].setVisible(i < darbySouls);
        }

        // Play pressure music when ANY chip is lost
        if (playerSouls < previousPlayerSouls || darbySouls < previousDarbySouls) {
            sound.playPressureMusic();
        }

        // Update previous values
        previousPlayerSouls = playerSouls;
        previousDarbySouls = darbySouls;
    }

    private void hideCards() { root.getChildren().removeIf(n -> n.getUserData() != null && !"dealer".equals(n.getUserData())); }
    private void hideTextLabels() { moneyLabel.setVisible(false); playerScoreLabel.setVisible(false); dealerScoreLabel.setVisible(false); }
    private void showTextLabels() { moneyLabel.setVisible(true); playerScoreLabel.setVisible(true); dealerScoreLabel.setVisible(true); }
    private void delayThen(double seconds, Runnable action) {
        PauseTransition delay = new PauseTransition(Duration.seconds(seconds));
        delay.setOnFinished(e -> action.run());
        delay.play();
    }
    private void showDramaticText(String text, double x, double y) {
        Label label = new Label(text);
        label.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #ffcc00; -fx-effect: dropshadow(gaussian, black, 5, 0.5, 3, 3);");
        label.setLayoutX(x);
        label.setLayoutY(y);
        root.getChildren().add(label);
        FadeTransition fade = new FadeTransition(Duration.seconds(1.5), label);
        fade.setFromValue(1);
        fade.setToValue(0);
        fade.setOnFinished(e -> root.getChildren().remove(label));
        fade.play();
        TranslateTransition slide = new TranslateTransition(Duration.seconds(1.5), label);
        slide.setByY(-50);
        slide.play();
    }

    private void showInvalidBetMessage() {
        ImageView invalidMsg = new ImageView(new Image(getClass().getResource("/invalid_bet.png").toExternalForm()));
        invalidMsg.setLayoutX(850);
        invalidMsg.setLayoutY(200);
        root.getChildren().add(invalidMsg);
        delayThen(1.5, () -> root.getChildren().remove(invalidMsg));
    }

    // ==================== SPECIAL ABILITIES ====================
    private void activateAllIn() {
        if (!canUseAllIn) return;
        int totalMoney = game.getPlayerMoney();
        if (totalMoney < 500) {
            showDramaticText("NOT ENOUGH SOULS!", 900, 300);
            return;
        }
        canUseAllIn = false;
        wasAllIn = true;
        allInBtn.setVisible(false);
        game.placeBet(totalMoney);
        showDramaticText("ALL IN! BET YOUR SOUL!", 900, 300);
        sound.playSound("/allIn.wav");

        root.getChildren().removeAll(betInput, confirmBetBtn, allInBtn);
        playShuffleAnimation(() -> {
            game.startGame();
            timeStopBtn.setVisible(true);
            hideDealerCard = true;
            renderHands();
            hitBtn.setVisible(true);
            standBtn.setVisible(true);
        });
    }

    private void activateTimeStop() {
        if (!canUseTimeStop) return;
        canUseTimeStop = false;
        timeStopBtn.setDisable(true);
        timeStopBtn.setText("USED");
        sound.pauseBackgroundMusic();
        String previousBg = lastBg;
        dealerAnimator.stopAnimation();

        FadeTransition fadeOut = new FadeTransition(Duration.seconds(0.5), currentBg);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        fadeOut.setOnFinished(e -> {
            setBackground(timeStopBackgrounds[currentBgIndex]);
            currentBg.setOpacity(0);
            FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.5), currentBg);
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);
            fadeIn.play();
        });
        fadeOut.play();

        sound.playImmediateSound("/timeStop.wav");

        revealedCard = game.peekNextCard();
        if (revealedCard != null) {
            ImageView cardPreview = new ImageView(new Image(getClass().getResource(revealedCard.getImagePath()).toExternalForm()));
            cardPreview.setFitWidth(100);
            cardPreview.setFitHeight(140);
            cardPreview.setLayoutX(900);
            cardPreview.setLayoutY(250);
            cardPreview.setOpacity(0);
            cardPreview.toFront();
            root.getChildren().add(cardPreview);
            FadeTransition fadeInCard = new FadeTransition(Duration.seconds(0.3), cardPreview);
            fadeInCard.setFromValue(0);
            fadeInCard.setToValue(1);
            fadeInCard.play();
            delayThen(3, () -> {
                FadeTransition fadeOutCard = new FadeTransition(Duration.seconds(0.3), cardPreview);
                fadeOutCard.setFromValue(1);
                fadeOutCard.setToValue(0);
                fadeOutCard.setOnFinished(e -> root.getChildren().remove(cardPreview));
                fadeOutCard.play();
            });
        }

        delayThen(2, () -> sound.playImmediateSound("/timeMovesAgain.wav"));

        delayThen(4, () -> {
            FadeTransition fadeOut2 = new FadeTransition(Duration.seconds(0.5), currentBg);
            fadeOut2.setFromValue(1);
            fadeOut2.setToValue(0);
            fadeOut2.setOnFinished(e -> {
                setBackground(previousBg);
                currentBg.setOpacity(0);
                FadeTransition fadeIn2 = new FadeTransition(Duration.seconds(0.5), currentBg);
                fadeIn2.setFromValue(0);
                fadeIn2.setToValue(1);
                fadeIn2.play();
            });
            fadeOut2.play();
            sound.resumeBackgroundMusic();
            dealerAnimator.playAnimation("wait", 15, 1.7, true);
            sound.playSound("/timeResume.wav");
            revealedCard = null;
        });
    }

    // ==================== END ROUND & GAME OVER ====================
    private void endRound(String message) {
        updateMoney();
        hitBtn.setDisable(true);
        standBtn.setDisable(true);
        hitBtn.setVisible(false);
        standBtn.setVisible(false);

        if (game.getPlayerMoney() <= 0) { enterGameOverDangerZone(); return; }

        boolean playerLost = message.equals("Dealer wins") || message.equals("You busted!");
        int currentBet = game.getCurrentBet();
        int playerMoney = game.getPlayerMoney();
        int betPercent = (int)((double)currentBet / playerMoney * 100);

        boolean showGif = currentBet >= 500 && Math.random() < 0.5;
        boolean reached2000 = !specialGifShown && game.getPlayerMoney() >= 2000;

        delayThen(0.5, () -> {
            if (message.equals("Draw")) sound.playImmediateSound("/draw.wav");
            else if (!playerLost) {
                sound.playImmediateSound("/laser.wav");
                delayThen(0.2, () -> sound.playImmediateSound("/perfect.wav"));
            } else {
                sound.playImmediateSound("/down.wav");
                setDarbyFace("winning_face.png");
            }
        });

        if (wasAllIn && !playerLost) {
            canUseTimeStop = true;
            timeStopBtn.setDisable(false);
            timeStopBtn.setText("STOP TIME");
            showDramaticText("SOUL SAVED! ZA WARUDO RESTORED!", 900, 300);
            wasAllIn = false;
        }

        if (reached2000) specialGifShown = true;

        // ===== BALANCED CHIP LOGIC =====
        if (!playerLost && !message.equals("Draw")) {
            int chipsTaken = 0;

            // Base chip gain
            if (betPercent >= 51) {
                chipsTaken = 2;  // High risk = high reward
            } else if (betPercent >= 21) {
                chipsTaken = 1;  // Medium risk = medium reward
            } else {
                chipsTaken = 0;  // Low risk = no soul gain
            }

            // Skill bonus (encourages good play)
            if (game.getPlayer().getCards().size() == 2 && game.getPlayer().getValue() == 21) {
                chipsTaken += 1;  // Blackjack = +1 bonus
                showDramaticText("BLACKJACK! +1 SOUL!", 900, 150);
            }
            if (game.getPlayer().getCards().size() >= 5) {
                chipsTaken += 1;  // 5 cards = +1 bonus
                showDramaticText("5 CARDS! +1 SOUL!", 900, 150);
            }

            chipsTaken = Math.min(chipsTaken, 3);  // Max 3 souls per win

            if (chipsTaken > 0) {
                darbySouls = Math.max(darbySouls - chipsTaken, 0);
                updateChipsDisplay();
                showDramaticText("+" + chipsTaken + " SOUL!", 900, 150);
            }

            if (darbySouls <= 2 && !specialGifShown) {
                setDarbyFace("losing_face.png");
                specialGifShown = true;
                triggerVictoryCelebration();
                return;
            }
            if (darbySouls == 0) { triggerGameVictory(); return; }
        }

        if (playerLost) {
            int chipsLost = 0;

            // Base chip loss
            if (betPercent >= 51) {
                chipsLost = 2;   // High risk = big loss
            } else if (betPercent >= 21) {
                chipsLost = 1;   // Medium risk = small loss
            } else {
                chipsLost = 0;   // Low risk = safe
            }

            // Bust penalty (punishes bad play)
            if (message.equals("You busted!")) {
                chipsLost += 1;  // Bust = extra soul lost
                showDramaticText("BUST! EXTRA SOUL LOST!", 900, 150);
            }

            chipsLost = Math.min(chipsLost, 2);  // Max 2 souls per loss

            if (chipsLost > 0) {
                playerSouls = Math.max(playerSouls - chipsLost, 0);
                updateChipsDisplay();
                showDramaticText("-" + chipsLost + " SOUL!", 900, 150);

                // Danger zone when at 2 souls or less
                if (playerSouls <= 2 && !dangerZoneActive) {
                    enterDangerZone();
                    return;
                }

                if (playerSouls == 0) {
                    enterGameOverDangerZone();
                    return;
                }
            }
        }

        delayThen(0.5, () -> {
            isInRound = false;
            hideCards();
            dealerAnimator.hideDealer();
            hideTextLabels();

            if (reached2000) {
                sound.playRandomSound("/scream.wav", "/scream2.wav", "/scream3.wav");
                setBackground("/special.gif");
                if (!musicChanged) { musicChanged = true; sound.changeToWinningMusic(); }
                delayThen(6, () -> showPlayAgainScreen());
            }
            else if (playerLost) handleLoss(message, currentBet, showGif);
            else if (message.equals("Draw")) showPlayAgainScreen();
            else handleWin(showGif);
        });
        sound.clearSoundQueue();
    }

    private void handleLoss(String message, int currentBet, boolean showGif) {
        winStreak = 0;
        int chipsLost = currentBet >= 500 ? 2 : (currentBet >= 300 && message.equals("You busted!")) ? 2 : (currentBet >= 200 ? 1 : 0);

        if (chipsLost > 0) {
            playerSouls = Math.max(playerSouls - chipsLost, 0);
            updateChipsDisplay();
            if (playerSouls <= 2 && !dangerZoneActive) {setDarbyFace("yourTurn_face.png"); enterDangerZone(); return; }
            if (playerSouls <= 0) { enterGameOverDangerZone(); return; }

            if (!hasPlayedChipStolenVideo) {
                hasPlayedChipStolenVideo = true;
                hideAllUI();
                videoManager.playVideo(rand.nextBoolean() ? "/chipStolen.mp4" : "/chipStolen2.mp4", () -> {
                    showAllUI();
                    showPlayAgainScreen();
                });
                return;
            }
        }

        if (showGif) {
            sound.playRandomSound("/laugh.wav", "/laugh2.wav");
            setBackground("/losing.gif");
            delayThen(2, this::showPlayAgainScreen);
        } else {
            sound.playRandomSound("/laugh.wav", "/laugh2.wav");
            dealerAnimator.playAnimation("show", 6, 1, false);
            showPlayAgainScreen();
        }
    }

    private void handleWin(boolean showGif) {
        if (showGif) {
            setDarbyFace("darbyScared_face.png");
            sound.playRandomSound("/scream.wav", "/scream2.wav", "/scream3.wav");
            setBackground(winGifs[rand.nextInt(winGifs.length)]);
            delayThen(4, this::showPlayAgainScreen);
        } else {
            setDarbyFace("darbyScared_face.png");
            dealerAnimator.playAnimation("scared", 6, 0.8, false);
            sound.playRandomSound("/dealerLoseRound1.wav", "/dealerLoseRound2.wav", "/scream2.wav");
            showPlayAgainScreen();
        }
    }

    private void enterDangerZone() {
        dangerZoneActive = true;
        hitBtn.setVisible(false);
        standBtn.setVisible(false);
        hideCards();
        hideTextLabels();

        videoManager.playVideo("/chipStolen2.mp4", () -> {
            setBackground("/lighsOffBg.png");
            delayThen(0.5, () -> {
                animateStandAppearance(dangerBackgrounds[currentBgIndex]);
                delayThen(1.5, () -> { showTextLabels(); showPlayAgainScreen(); });
            });
        });
    }

    private void animateStandAppearance(String finalBg) {
        FadeTransition fade = new FadeTransition(Duration.seconds(1.5), currentBg);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.setOnFinished(e -> setBackground(finalBg));
        fade.play();
    }



    private void playCenteredVideo(String videoPath, Runnable onFinished) {
        try {
            Media media = new Media(getClass().getResource(videoPath).toExternalForm());
            MediaPlayer player = new MediaPlayer(media);
            MediaView view = new MediaView(player);

            // Center the video (adjust size as needed)
            view.setFitWidth(900);
            view.setFitHeight(675);
            view.setPreserveRatio(true);
            view.setLayoutX((1408 - 900) / 2);
            view.setLayoutY((768 - 675) / 2);

            // Add black background
            Rectangle blackBg = new Rectangle(0, 0, 1408, 768);
            blackBg.setFill(Color.BLACK);
            root.getChildren().add(blackBg);
            blackBg.toFront();

            root.getChildren().add(view);
            view.toFront();

            player.setOnEndOfMedia(() -> {
                root.getChildren().remove(blackBg);
                root.getChildren().remove(view);
                player.dispose();
                if (onFinished != null) onFinished.run();
            });

            player.play();
        } catch (Exception e) {
            System.out.println("Error playing centered video: " + e.getMessage());
            if (onFinished != null) onFinished.run();
        }
    }

    private void enterGameOverDangerZone() {
        dangerZoneActive = true;
        hitBtn.setVisible(false);
        standBtn.setVisible(false);
        hideCards();
        hideTextLabels();
        if (dealerAnimator != null) dealerAnimator.hideDealer();
        sound.stopBackgroundMusic();

        playCenteredVideo("/standAttack.mp4", () -> {
            sound.playLossMusic();
            sound.playImmediateSound("/continue.wav");
            setBackground("/gameover.gif");
            delayThen(3, this::showReplayButton);
        });
    }

    private void showReplayButton() {
        // REMOVE all UI elements instead of just hiding
        root.getChildren().removeIf(n ->
                n == hitBtn || n == standBtn || n == timeStopBtn || n == allInBtn ||
                        n == moneyLabel || n == playerScoreLabel || n == dealerScoreLabel ||
                        (n instanceof ImageView && n.getUserData() != null) // removes cards
        );

        // Remove chip images
        for (ImageView img : playerChipImages) {
            if (img != null) root.getChildren().remove(img);
        }
        for (ImageView img : darbyChipImages) {
            if (img != null) root.getChildren().remove(img);
        }

        // Remove any rectangles (panels)
        root.getChildren().removeIf(n -> n instanceof Rectangle);

        // Remove dealer
        dealerAnimator.hideDealer();

        // Add ONLY buttons
        Button replayBtn = new Button("PLAY AGAIN");
        replayBtn.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 14px; -fx-padding: 10 30; -fx-background-color: #000000; -fx-border-color: #00ff00; -fx-border-width: 2; -fx-text-fill: #00ff00;");
        replayBtn.setLayoutX(550);
        replayBtn.setLayoutY(580);

        Button mainMenuBtn = new Button("MAIN MENU");
        mainMenuBtn.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 14px; -fx-padding: 10 30; -fx-background-color: #000000; -fx-border-color: #ff4444; -fx-border-width: 2; -fx-text-fill: #ff4444;");
        mainMenuBtn.setLayoutX(550);
        mainMenuBtn.setLayoutY(650);

        replayBtn.setOnAction(e -> {
            sound.stopBackgroundMusic();
            Stage stage = (Stage) root.getScene().getWindow();
            GameUIStory newUI = new GameUIStory(stage, new Game());
            newUI.playSitAnimation();
            stage.setScene(newUI.getScene());
        });

        mainMenuBtn.setOnAction(e -> {
            sound.stopBackgroundMusic();
            Stage stage = (Stage) root.getScene().getWindow();
            stage.close();
            new MainFX().start(new Stage());
        });

        root.getChildren().addAll(replayBtn, mainMenuBtn);
    }

    private void triggerVictoryCelebration() {
        hideAllUI();
        hideCards();
        sound.playRandomSound("/scream.wav", "/scream2.wav", "/scream3.wav");
        setBackground("/special.gif");
        if (!musicChanged) { musicChanged = true; sound.changeToWinningMusic(); }
        delayThen(6, () -> {
            dealerAnimator.playAnimation("wait", 4, 1.7, true);
            showPlayAgainScreen();
        });
    }

    private void triggerGameVictory() {
        sound.playImmediateSound("/KO.wav");
        hideAllUI();
        hideCards();
        hideTextLabels();

        Media retiredMedia = new Media(getClass().getResource("/retired.mp4").toExternalForm());
        MediaPlayer retiredPlayer = new MediaPlayer(retiredMedia);
        MediaView retiredView = new MediaView(retiredPlayer);
        retiredView.setFitWidth(1408);
        retiredView.setFitHeight(768);
        root.getChildren().add(retiredView);
        retiredView.toFront();
        retiredPlayer.setCycleCount(MediaPlayer.INDEFINITE);
        retiredPlayer.play();

        delayThen(2, () -> {
            ImageView retiredImg = new ImageView(new Image(getClass().getResourceAsStream("/retired.png")));
            retiredImg.setFitWidth(1408);
            retiredImg.setFitHeight(768);
            retiredImg.setOpacity(0.8);
            root.getChildren().add(retiredImg);
            retiredImg.toFront();
            sound.playImmediateSound("/retired.wav");
        });

        delayThen(3, this::showPlayAgainButtonOnly);
    }

    private void showPlayAgainButtonOnly() {
        Button replayBtn = new Button("PLAY AGAIN");
        replayBtn.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 14px; -fx-padding: 10 30; -fx-background-color: #000000; -fx-border-color: #00ff00; -fx-border-width: 2; -fx-text-fill: #00ff00;");
        replayBtn.setLayoutX(600);
        replayBtn.setLayoutY(600);
        replayBtn.setOnAction(e -> {
            sound.stopBackgroundMusic();
            Stage stage = (Stage) root.getScene().getWindow();
            GameUIStory newUI = new GameUIStory(stage, new Game());
            newUI.playSitAnimation();
            delayThen(1.7, newUI::playWaitAnimation);
            stage.setScene(newUI.getScene());
        });
        root.getChildren().add(replayBtn);
    }

    private void showPlayAgainScreen() {
        Runnable showScreen = () -> {
            dealerAnimator.showDealer();
            showTextLabels();
            setBackground(dangerZoneActive ? dangerBackgrounds[currentBgIndex] : normalBackgrounds[currentBgIndex]);
            showNextRoundButton();
            // Reset round state for next round
            isInRound = false;
            hitBtn.setDisable(false);
            standBtn.setDisable(false);
        };

        if (game.getPlayerMoney() < 100) {
            sound.playRandomSound("/kono_darby.wav", "/almost.wav", "/almost2.wav");
            dealerAnimator.playAnimation("win", 7, 1.5, false);
            delayThen(1.5, showScreen);
        } else showScreen.run();
    }

    private void showNextRoundButton() {
        nextRoundBtn = new Button("PLAY AGAIN");
        nextRoundBtn.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 14px; -fx-padding: 10 25; -fx-background-color: #000000; -fx-border-color: #00ff00; -fx-border-width: 2; -fx-text-fill: #00ff00;");
        nextRoundBtn.setLayoutX(600);
        nextRoundBtn.setLayoutY(680);

        nextRoundBtn.setOnAction(e -> {
            sound.playImmediateSound("/continue.wav");
            setDarbyFace("darby_face.png");
            showDramaticText("CONTINUE", 900, 150);
            root.getChildren().remove(nextRoundBtn);
            root.getChildren().remove(betInput);
            root.getChildren().remove(confirmBetBtn);
            isInRound = false;
            showBetUI();
        });

        root.getChildren().add(nextRoundBtn);
    }

    private void hideAllUI() {
        dealerAnimator.hideDealer();
        hitBtn.setVisible(false);
        standBtn.setVisible(false);
        timeStopBtn.setVisible(false);
        moneyLabel.setVisible(false);
        playerScoreLabel.setVisible(false);
        dealerScoreLabel.setVisible(false);
        for (ImageView img : playerChipImages) if (img != null) img.setVisible(false);
        for (ImageView img : darbyChipImages) if (img != null) img.setVisible(false);
    }

    private void showAllUI() {
        dealerAnimator.showDealer();
        hitBtn.setVisible(true);
        standBtn.setVisible(true);
        timeStopBtn.setVisible(true);
        moneyLabel.setVisible(true);
        playerScoreLabel.setVisible(true);
        dealerScoreLabel.setVisible(true);
        updateChipsDisplay();
        updateMoney();
    }

    // ==================== ANIMATIONS ====================
    public void playSitAnimation() {
        if (dealerAnimator != null) {
            dealerAnimator.playAnimation("sit", 16, 1.7, false);
            sound.playRandomSound("/goAhead.wav", "/darby.wav");
        }
    }

    public void playWaitAnimation() {
        if (dealerAnimator != null) dealerAnimator.playAnimation("wait", 4, 1.7, true);
    }
}