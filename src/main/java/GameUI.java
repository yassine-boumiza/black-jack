import javafx.animation.TranslateTransition;
import javafx.animation.PauseTransition;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.Pane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;
import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileWriter;
import java.io.InputStream;
import java.util.Scanner;
import java.util.Random;

import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.text.Font;

public class GameUI {
    private VideoManager videoManager;
    private boolean dangerZoneActive = false;
    private SoundManager sound = new SoundManager();
    private ImageView dealerFacePopup;
    private boolean hasWonSpecialMusic = false;
    private boolean musicChanged = false;
    private Clip backgroundMusic;
    private DealerAnimator dealerAnimator;
    private final String[] shuffleGifs = {"/shuffle2.gif", "/shuffle.gif", "/shuffle3.gif","/shuffle4.gif"};
    private String[] musicFiles = {"/background_music2.wav", "/background_music.wav" , "/background_music1.wav" ,"/background_music3.wav"};
    private boolean isInRound = false;
    private Pane root;
    private Scene scene;
    private Game game;
    private String[] winGifs = {"/you_win.gif", "/you_win2.gif"};
    private boolean specialGifShown = false;
    private Random rand = new Random();

    private final double DEALER_Y = 260;
    private final double DEALER_START_X = 550;
    private final double PLAYER_Y = 520;
    private final double PLAYER_START_X = 520;
    private final double OFFSET = 45;

    private ImageView currentBg;
    private ImageView shuffleGifView;
    private TextField betInput;
    private Button confirmBetBtn;
    private Button hitBtn;
    private Button standBtn;
    private Button nextRoundBtn;
    private Label moneyLabel;
    private Label playerScoreLabel;
    private Label dealerScoreLabel;
    private boolean hideDealerCard = true;

    public GameUI(Stage stage, Game game) {
        this.game = game;
        root = new Pane();
        videoManager = new VideoManager(root);
        sound.playRandomBackgroundMusic();
        dealerAnimator = new DealerAnimator(root);

        // Load font
        try {
            Font.loadFont(getClass().getResourceAsStream("/fonts/PressStart2P.ttf"), 14);
        } catch (Exception e) {
            System.out.println("Font not found, using default");
        }

        final int WIDTH = 1408;
        final int HEIGHT = 768;

        // MONEY
        moneyLabel = new Label();
        moneyLabel.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 16px; -fx-text-fill: #00ff00;");
        moneyLabel.setLayoutX(40);
        moneyLabel.setLayoutY(30);
        moneyLabel.setText("MONEY: $1000");

        // SCORES
        playerScoreLabel = new Label();
        dealerScoreLabel = new Label();
        playerScoreLabel.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 14px; -fx-text-fill: #88ff88;");
        dealerScoreLabel.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 14px; -fx-text-fill: #ff8888;");
        playerScoreLabel.setLayoutX(850);
        playerScoreLabel.setLayoutY(650);
        dealerScoreLabel.setLayoutX(400);
        dealerScoreLabel.setLayoutY(200);
        root.getChildren().addAll(moneyLabel, playerScoreLabel, dealerScoreLabel);

        // BUTTONS
        hitBtn = new Button("HIT");
        standBtn = new Button("STAND");

        String arcadeBtnStyle = "-fx-font-family: 'Press Start 2P'; -fx-font-size: 14px; -fx-padding: 8 20; -fx-background-color: #000000; -fx-border-color: #00ff00; -fx-border-width: 2; -fx-text-fill: #00ff00;";
        String arcadeStandStyle = "-fx-font-family: 'Press Start 2P'; -fx-font-size: 14px; -fx-padding: 8 20; -fx-background-color: #000000; -fx-border-color: #ff4444; -fx-border-width: 2; -fx-text-fill: #ff4444;";

        hitBtn.setStyle(arcadeBtnStyle);
        standBtn.setStyle(arcadeStandStyle);
        hitBtn.setLayoutX(600);
        hitBtn.setLayoutY(680);
        standBtn.setLayoutX(750);
        standBtn.setLayoutY(680);
        hitBtn.setVisible(false);
        standBtn.setVisible(false);
        root.getChildren().addAll(hitBtn, standBtn);

        hitBtn.setOnAction(e -> {
            int oldValue = game.getPlayer().getValue();
            game.playerHit();
            renderHands();
            int newValue = game.getPlayer().getValue();

            if (game.getCurrentBet() >= 10 && game.getPlayer().getValue() >= 18 && game.getPlayer().getValue() <= 21) {
                sound.playRandomSound("/scared1.wav", "/scared2.wav");
                dealerAnimator.playAnimation("good", 8, 0.5, false);
            }

            if (newValue <= 21 && newValue > oldValue) {
                sound.playImmediateSound("/laser.wav");
            }

            if (game.getPlayer().isBust()) {
                endRound("You busted!");
            }
        });

        standBtn.setOnAction(e -> {
            hideDealerCard = false;
            game.dealerTurn();
            game.resolveRound();
            renderHands();
            String result = game.getWinner();
            if (result.equals("Player wins")) {
                sound.playImmediateSound("/laser.wav");
            }
            endRound(result);
        });

        showBetUI();
        scene = new Scene(root, WIDTH, HEIGHT);
    }

    //animation sit and wait
    public Scene getScene() { return scene; }

    public void playSitAnimation() {
        if (dealerAnimator != null) {
            dealerAnimator.playAnimation("sit", 16, 1.7, false);
            sound.playRandomSound("/goAhead.wav", "/darby.wav");
        }
    }

    public void playWaitAnimation() {
        if (dealerAnimator != null) {
            dealerAnimator.playAnimation("wait", 4, 1.7, true);
        }
    }

    //dangerZone bg change
    private void enterDangerZone() {
        dangerZoneActive = true;
        hitBtn.setDisable(true);
        standBtn.setDisable(true);
        hitBtn.setVisible(false);
        standBtn.setVisible(false);
        hideCards();
        hideTextLabels();
        sound.stopBackgroundMusic();

        videoManager.playVideo("/standAppear.mp4", () -> {
            sound.playDangerMusic();
            setBackground("/lighsOffBg.png");
            PauseTransition darkDelay = new PauseTransition(Duration.seconds(0.5));
            darkDelay.setOnFinished(e -> {
                animateStandAppearance();
                PauseTransition wait = new PauseTransition(Duration.seconds(1.5));
                wait.setOnFinished(e2 -> {
                    showTextLabels();
                    showPlayAgainScreen();
                });
                wait.play();
            });
            darkDelay.play();
        });
    }

    private void animateStandAppearance() {
        String imagePath = "/dangerZone_5.png";
        Image standImage = new Image(getClass().getResource(imagePath).toExternalForm());
        ImageView standOverlay = new ImageView(standImage);
        standOverlay.setFitWidth(1408);
        standOverlay.setFitHeight(768);
        standOverlay.setOpacity(0);
        root.getChildren().add(standOverlay);
        FadeTransition fade = new FadeTransition(Duration.seconds(1.5), standOverlay);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
        fade.setOnFinished(e -> {
            if (currentBg != null) root.getChildren().remove(currentBg);
            currentBg = standOverlay;
            dealerAnimator.bringToFront();
        });
    }


    private void hideCards() {
        root.getChildren().removeIf(n -> n.getUserData() != null && !"dealer".equals(n.getUserData()));
    }

    private void showCards() {
        if (isInRound) renderHands();
    }


    private void setBackground(String imagePath) {
        System.out.println("Loading: " + imagePath);
        if (currentBg != null) root.getChildren().remove(currentBg);
        java.net.URL url = getClass().getResource(imagePath);
        if (url == null) {
            System.out.println("FILE NOT FOUND: " + imagePath);
            return;
        }
        Image bg = new Image(url.toExternalForm());
        currentBg = new ImageView(bg);
        currentBg.setFitWidth(1408);
        currentBg.setFitHeight(768);
        root.getChildren().add(0, currentBg);
        if (dealerAnimator != null) dealerAnimator.bringToFront();
    }

    private void showBetUI() {
        updateMoney();
        if (dangerZoneActive) {
            // keep danger bg
        } else {
            setBackground("/background.png");
        }
        dealerAnimator.bringToFront();

        betInput = new TextField();
        betInput.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 14px; -fx-background-color: #000000; -fx-border-color: #00ff00; -fx-border-width: 2; -fx-text-fill: #00ff00; -fx-padding: 5 10;");
        betInput.setLayoutX(880);
        betInput.setLayoutY(260);

        confirmBetBtn = new Button("OK");
        confirmBetBtn.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 14px; -fx-padding: 8 20; -fx-background-color: #000000; -fx-border-color: #00ff00; -fx-border-width: 2; -fx-text-fill: #00ff00;");
        confirmBetBtn.setLayoutX(1040);
        confirmBetBtn.setLayoutY(260);

        confirmBetBtn.setOnAction(e -> {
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
                    root.getChildren().remove(betInput);
                    root.getChildren().remove(confirmBetBtn);
                    playShuffleAnimation(() -> {
                        game.startGame();
                        hideDealerCard = true;
                        renderHands();
                        hitBtn.setVisible(true);
                        standBtn.setVisible(true);
                        hitBtn.setDisable(false);
                        standBtn.setDisable(false);
                    });
                } else {
                    showInvalidBetMessage();
                }
            } catch (Exception ex) {
                showInvalidBetMessage();
            }
        });
        root.getChildren().addAll(betInput, confirmBetBtn);
    }

    private void showInvalidBetMessage() {
        ImageView invalidMsg = new ImageView(new Image(getClass().getResource("/invalid_bet.png").toExternalForm()));
        invalidMsg.setLayoutX(850);
        invalidMsg.setLayoutY(200);
        root.getChildren().add(invalidMsg);
        PauseTransition delay = new PauseTransition(Duration.seconds(1.5));
        delay.setOnFinished(ev -> root.getChildren().remove(invalidMsg));
        delay.play();
    }

    private void hideTextLabels() {
        moneyLabel.setVisible(false);
        playerScoreLabel.setVisible(false);
        dealerScoreLabel.setVisible(false);
    }

    private void showTextLabels() {
        moneyLabel.setVisible(true);
        playerScoreLabel.setVisible(true);
        dealerScoreLabel.setVisible(true);
    }

    private void saveHighScore() {
        int currentMoney = game.getPlayerMoney();
        try {
            File file = new File("challenge_highscore.txt");
            int highScore = 0;
            if (file.exists()) {
                Scanner scanner = new Scanner(file);
                highScore = scanner.nextInt();
                scanner.close();
            }
            if (currentMoney > highScore) {
                FileWriter writer = new FileWriter("challenge_highscore.txt");
                writer.write(String.valueOf(currentMoney));
                writer.close();
            }
        } catch (Exception e) {}
    }

    private void playShuffleAnimation(Runnable onFinished) {
        hideCards();
        dealerAnimator.hideDealer();
        hideTextLabels();
        int randomIndex = (int)(Math.random() * shuffleGifs.length);
        String shuffleGif = shuffleGifs[randomIndex];
        setBackground(shuffleGif);
        PauseTransition delay = new PauseTransition(Duration.seconds(3));
        delay.setOnFinished(e -> {
            if (dangerZoneActive) {
                setBackground("/dangerZone_5.png");
            } else {
                setBackground("/background.png");
            }
            dealerAnimator.showDealer();
            PauseTransition smallDelay = new PauseTransition(Duration.seconds(0.01));
            smallDelay.setOnFinished(e2 -> {
                sound.playImmediateSound("/go.wav");
                showDramaticText("GO", 900, 150);
                dealerAnimator.playAnimation("card", 7, 1, false);
            });
            smallDelay.play();
            showTextLabels();
            isInRound = true;
            if (game.getDealer() != null && game.getPlayer() != null) renderHands();
            if (onFinished != null) onFinished.run();
        });
        delay.play();
    }

    private void renderHands() {
        if (game.getDealer() == null || game.getPlayer() == null) return;
        root.getChildren().removeIf(n -> n.getUserData() != null && !n.getUserData().equals("dealer"));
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
                Image back = new Image(getClass().getResource("/cards/back.jpg").toExternalForm());
                cardView = new ImageView(back);
            } else {
                cardView = createCardView(card);
            }
            double x = startX + i * OFFSET;
            cardView.setLayoutX(700);
            cardView.setLayoutY(200);
            cardView.setFitWidth(110);
            cardView.setPreserveRatio(true);
            cardView.setUserData(hand);
            root.getChildren().add(cardView);
            animateCard(cardView, x, y);
            i++;
        }
    }

    private ImageView createCardView(Card card) {
        java.net.URL url = getClass().getResource(card.getImagePath());
        if (url == null) return new ImageView();
        return new ImageView(new Image(url.toExternalForm()));
    }

    private void animateCard(ImageView card, double x, double y) {
        TranslateTransition tt = new TranslateTransition(Duration.millis(300), card);
        tt.setToX(x - card.getLayoutX());
        tt.setToY(y - card.getLayoutY());
        tt.play();
    }

    private void updateMoney() {
        moneyLabel.setText("MONEY: $" + game.getPlayerMoney());
    }

    private void updateScores() {
        playerScoreLabel.setText("PLAYER: " + game.getPlayer().getValue());
        if (!hideDealerCard) {
            dealerScoreLabel.setText("DEALER: " + game.getDealer().getValue());
        }
    }

    private void enterGameOverDangerZone() {
        dangerZoneActive = true;
        hitBtn.setDisable(true);
        standBtn.setDisable(true);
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


    //show play again walla main menu
    private void showReplayButton() {
        Button replayBtn = new Button("PLAY AGAIN");
        replayBtn.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 14px; -fx-padding: 10 30; -fx-background-color: #000000; -fx-border-color: #00ff00; -fx-border-width: 2; -fx-text-fill: #00ff00;");
        replayBtn.setLayoutX(600);
        replayBtn.setLayoutY(580);
        replayBtn.setOnMouseEntered(e -> sound.playHoverSound());

        Button mainMenuBtn = new Button("MAIN MENU");
        mainMenuBtn.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 14px; -fx-padding: 10 30; -fx-background-color: #000000; -fx-border-color: #ff4444; -fx-border-width: 2; -fx-text-fill: #ff4444;");
        mainMenuBtn.setLayoutX(600);
        mainMenuBtn.setLayoutY(650);
        mainMenuBtn.setOnMouseEntered(e -> sound.playHoverSound());

        replayBtn.setOnAction(e -> {
            sound.stopBackgroundMusic();
            Game newGame = new Game();
            GameUI newUI = new GameUI((Stage) root.getScene().getWindow(), newGame);
            sound.playImmediateSound("/startClick.wav");
            newUI.playSitAnimation();
            PauseTransition delay = new PauseTransition(Duration.seconds(1.7));
            delay.setOnFinished(e2 -> newUI.playWaitAnimation());
            delay.play();
            Stage stage = (Stage) root.getScene().getWindow();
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



    private void endRound(String message) {
        updateMoney();

        if (message.equals("Draw")) {
            PauseTransition delay = new PauseTransition(Duration.seconds(0.8));
            delay.setOnFinished(e -> sound.playImmediateSound("/draw.wav"));
            delay.play();
            hitBtn.setDisable(true);
            standBtn.setDisable(true);
            hitBtn.setVisible(false);
            standBtn.setVisible(false);
            showPlayAgainScreen();
            return;
        }

        hitBtn.setDisable(true);
        standBtn.setDisable(true);
        hitBtn.setVisible(false);
        standBtn.setVisible(false);

        if (game.getPlayerMoney() <= 0) {
            saveHighScore();
            enterGameOverDangerZone();
            return;
        }

        if (game.getPlayerMoney() <= 100 && !dangerZoneActive) {
            enterDangerZone();
            return;
        }

        boolean playerLost = message.equals("Dealer wins") || message.equals("You busted!");

        PauseTransition resultDelay = new PauseTransition(Duration.seconds(0.8));
        resultDelay.setOnFinished(e -> {
            if (!playerLost) sound.playImmediateSound("/perfect.wav");
            else sound.playImmediateSound("/down.wav");
        });
        resultDelay.play();

        int currentBet = game.getCurrentBet();
        boolean showGif = currentBet >= 500 && Math.random() < 0.5;
        boolean reached2000 = !specialGifShown && game.getPlayerMoney() >= 2000;

        if (reached2000) specialGifShown = true;

        PauseTransition showCardsDelay = new PauseTransition(Duration.seconds(0.5));
        showCardsDelay.setOnFinished(e -> {
            isInRound = false;
            hideCards();
            dealerAnimator.hideDealer();
            hideTextLabels();

            if (reached2000) {
                sound.playRandomSound("/scream.wav", "/scream2.wav", "/scream3.wav");
                setBackground("/special.gif");
                if (!musicChanged) {
                    musicChanged = true;
                    sound.changeToWinningMusic();
                }
                delayThen(6, () -> {
                    dealerAnimator.playAnimation("wait", 4, 1.7, true);
                    showPlayAgainScreen();
                });
            }
            else if (playerLost) {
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
            else {
                if (showGif) {
                    sound.playRandomSound("/scream.wav", "/scream2.wav", "/scream3.wav");
                    setBackground(winGifs[rand.nextInt(winGifs.length)]);
                    delayThen(4, this::showPlayAgainScreen);
                } else {
                    dealerAnimator.playAnimation("scared", 6, 0.8, false);
                    sound.playRandomSound("/dealerLoseRound1.wav", "/dealerLoseRound2.wav", "/scream2.wav");
                    showPlayAgainScreen();

                }
            }
        });
        showCardsDelay.play();
        sound.clearSoundQueue();
        saveHighScore();
    }

    private void delayThen(double seconds, Runnable action) {
        PauseTransition delay = new PauseTransition(Duration.seconds(seconds));
        delay.setOnFinished(e -> action.run());
        delay.play();
    }

    private void showPlayAgainScreen() {
        Runnable showScreen = () -> {
            dealerAnimator.showDealer();
            showTextLabels();
            if (dangerZoneActive) setBackground("/dangerZone_5.png");
            else setBackground("/background.png");
            showNextRoundButton();
        };

        if (game.getPlayerMoney() < 100) {
            sound.playRandomSound("/kono_darby.wav", "/almost.wav", "/almost2.wav");
            dealerAnimator.playAnimation("win", 7, 1.5, false);
            delayThen(1.5, showScreen);
        } else {
            showScreen.run();
        }
    }

    private void showNextRoundButton() {
        nextRoundBtn = new Button("PLAY AGAIN");
        nextRoundBtn.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 12px; -fx-padding: 8 20; -fx-background-color: #000000; -fx-border-color: #00ff00; -fx-border-width: 2; -fx-text-fill: #00ff00;");
        nextRoundBtn.setLayoutX(900);
        nextRoundBtn.setLayoutY(260);

        nextRoundBtn.setOnAction(e -> {
            sound.playImmediateSound("/continue.wav");
            showDramaticText("CONTINUE", 900, 150);
            root.getChildren().remove(nextRoundBtn);
            root.getChildren().remove(betInput);
            root.getChildren().remove(confirmBetBtn);
            isInRound = false;
            showBetUI();
        });

        root.getChildren().add(nextRoundBtn);
    }

    private void showDramaticText(String text, double x, double y) {
        Label dramaticLabel = new Label(text);
        dramaticLabel.setStyle("-fx-font-family: 'Press Start 2P'; -fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #ffcc00; -fx-effect: dropshadow(gaussian, black, 5, 0.5, 3, 3);");
        dramaticLabel.setLayoutX(x);
        dramaticLabel.setLayoutY(y);
        root.getChildren().add(dramaticLabel);
        FadeTransition fade = new FadeTransition(Duration.seconds(1.5), dramaticLabel);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        fade.setOnFinished(e -> root.getChildren().remove(dramaticLabel));
        fade.play();
        TranslateTransition slide = new TranslateTransition(Duration.seconds(1.5), dramaticLabel);
        slide.setByY(-50);
        slide.play();
    }
}