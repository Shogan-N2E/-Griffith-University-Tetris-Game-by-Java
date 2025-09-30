package ui;

import config.GameConfig;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;


import logic.Game;
import logic.ScoreManager;
import audio.AudioManager;

import java.util.HashMap;
import java.util.Map;

/**
 * SceneManager handles switching between screens in instance-based style.
 * Supports multiple players and keeps ScoreManager per instance.
 */
public class SceneManager {

    private final Stage primaryStage;
    private final ScoreManager scoreManager;
    private final Map<Integer, GameBoard> gameBoards = new HashMap<>();

    private static final double DESIGN_WIDTH = 1024;
    private static final double DESIGN_HEIGHT = 900;
    private double currentAspectRatio = DESIGN_WIDTH / DESIGN_HEIGHT;
    private boolean splashShown = false;
    private boolean programmaticResizeInProgress = false;
    private static final double SCREEN_USAGE = 0.9;
    private static final Duration RESIZE_ANIM = Duration.millis(160);

    public SceneManager(Stage stage, int numPlayers) {
        this.primaryStage = stage;
        this.scoreManager = new ScoreManager(numPlayers);
        this.primaryStage.setResizable(true);
        this.primaryStage.setTitle("Tetris Game");
        installAspectLock(primaryStage);
    }

    // ----------------------
    // GameBoard management

    public void unregisterGameBoard(int playerIndex) {
        gameBoards.remove(playerIndex);
    }

    public GameBoard getGameBoard(int playerIndex) {
        return gameBoards.get(playerIndex);
    }

    public ScoreManager getScoreManager() {
        return scoreManager;
    }

    // ----------------------
    // Initialization
    // ----------------------
    public void init() {
        if (!splashShown) {
            splashShown = true;
            showSplashScreen();
        } else {
            showMainScreen();
        }
        primaryStage.show();
        requestResizeToDesign();
    }

    // ----------------------
    // Screen switching
    // ----------------------
    public void showSplashScreen() {
        SplashScreen splash = new SplashScreen(primaryStage, this::showMainScreen);
        primaryStage.setScene(splash.getScene());
        requestResizeToDesign();
    }

    public void showMainScreen() {
        MainScreen start = new MainScreen(
                () -> showPlayScreen(GameConfig.getInstance()), // default single-player
                this::showConfigurationScreen,
                this::showHighScoreScreen,
                Platform::exit
        );
        Scene scene = new Scene(start.getRoot());
        applyStyles(scene);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Tetris - Main Menu");
        requestResizeToDesign();
    }

    public void showPlayScreen(GameConfig config) {
        int numPlayers = config.isExtendMode() ? 2 : 1;

        String[] playerTypes = new String[numPlayers];
        playerTypes[0] = config.getPlayerOneType();

        if (numPlayers == 2) {
            playerTypes[1] = config.getPlayerTwoType();
            if (playerTypes[1] == null || playerTypes[1].isBlank()) {
                playerTypes[1] = "Human";
            }
        }

        ScoreManager sm = this.scoreManager;
        GameBoard[] boards = new GameBoard[numPlayers];
        ControlPanel[] panels = new ControlPanel[numPlayers];

        // --- Root: StackPane to put background behind everything ---
        StackPane rootPane = new StackPane();

        // --- Background layer ---
        Pane background = new Pane();
        background.setId("play-background"); // set in CSS: image, cover, no-repeat
        rootPane.getChildren().add(background);

        // --- Foreground layout: VBox ---
        VBox rootContainer = new VBox(15);
        rootContainer.setAlignment(Pos.TOP_CENTER);
        rootContainer.getStyleClass().add("play-content");

        // --- Top: PLAY title + audio status ---
        Text playText = new Text("PLAY");
        playText.getStyleClass().add("play-label");
        playText.setFill(Color.web("#4CAF50"));
        playText.setStroke(Color.WHITE);
        playText.setStrokeWidth(2);

        Label audioStatus = new Label();
        audioStatus.getStyleClass().add("audio-status-label");
        var audio = AudioManager.getInstance();
        audioStatus.setText("Music: " + (audio.isMusicOn() ? "On" : "Off")
                + "  Sound: " + (audio.isSoundOn() ? "On" : "Off"));

        rootContainer.getChildren().addAll(playText, audioStatus);

        // --- Middle: framed GameBoards ---
        HBox allPlayers;
        if (numPlayers == 1) {
            // Single player
            boards[0] = new GameBoard(0, sm, this);
            panels[0] = boards[0].getControlPanel();

            VBox playerFrame = new VBox(boards[0].getRoot());
            playerFrame.getStyleClass().add("player-frame");

            allPlayers = new HBox(playerFrame);
            allPlayers.setAlignment(Pos.CENTER);
        } else {
            // Two players
            boards[0] = new GameBoard(0, sm, this);
            boards[1] = new GameBoard(1, sm, this);
            panels[0] = boards[0].getControlPanel();
            panels[1] = boards[1].getControlPanel();

            VBox playerFrame1 = new VBox(boards[0].getRoot());
            playerFrame1.getStyleClass().add("player-frame");
            VBox playerFrame2 = new VBox(boards[1].getRoot());
            playerFrame2.getStyleClass().add("player-frame");

            allPlayers = new HBox(20, playerFrame1, playerFrame2);
            allPlayers.setAlignment(Pos.CENTER);
        }
        rootContainer.getChildren().add(allPlayers);

        // --- Bottom: Back button + Author label ---
        Button backBtn = new Button("Back");
        backBtn.getStyleClass().add("back-button");
        backBtn.setOnAction(e -> {
            for (int i = 0; i < numPlayers; i++) {
                if (boards[i] != null) boards[i].onBackPressed(); // triggers exit overlay
            }
        });

        Label authorLabel = new Label("Author: PG1");
        authorLabel.getStyleClass().add("author-label");

        VBox bottomBox = new VBox(6, backBtn, authorLabel);
        bottomBox.setAlignment(Pos.CENTER);
        rootContainer.getChildren().add(bottomBox);

        // --- Add foreground to root ---
        rootPane.getChildren().add(rootContainer);

        // --- Build scene ---
        Scene scene = new Scene(rootPane, 900, 700);
        applyStyles(scene);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Tetris - Play");
        primaryStage.show();

        // --- Link boards to Game logic ---
        Game game = new Game(boards, panels, config, playerTypes);
        for (GameBoard b : boards) {
            if (b != null) b.setGameWithControls(game);
        }

        // --- Start the game ---
        game.start();

        // --- Hook global key input (NEW) ---
        scene.addEventHandler(javafx.scene.input.KeyEvent.KEY_PRESSED, e -> {
            for (GameBoard b : boards) {
                if (b != null) b.forwardKeyPress(e);
            }
        });

        primaryStage.show();

        // --- Adjust window after layout ---
        Platform.runLater(() -> adjustWindowSize(game, boards, rootContainer));

        // --- Focus first player board ---
        if (boards.length > 0 && boards[0] != null) boards[0].requestKeyFocus();
    }



    public void showConfigurationScreen() {
        ConfigurationScreen config = new ConfigurationScreen(this);
        Scene scene = new Scene(config.getRoot());
        applyStyles(scene);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Tetris - Configuration");
        requestResizeToDesign();
    }

    public void showHighScoreScreen() {
        HighScoreScreen highScore = new HighScoreScreen(scoreManager, this::showMainScreen);
        Scene scene = new Scene(highScore.getRoot());
        applyStyles(scene);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Tetris - High Scores");
        requestResizeToDesign();
    }

    // ----------------------
    // Dynamic resizing
    // ----------------------
    private void adjustWindowSize(Game game, GameBoard[] boards, VBox rootContainer) {
        double screenWidth = Screen.getPrimary().getVisualBounds().getWidth();
        double screenHeight = Screen.getPrimary().getVisualBounds().getHeight();

        for (GameBoard board : boards) {
            int COLS = board.getCols();
            int ROWS = board.getRows();
            double cellSize = 22;  // default

            double controlWidth = 220;
            double otherHeight = 160;

            double desiredWidth = COLS * cellSize + controlWidth + 40;
            double desiredHeight = ROWS * cellSize + otherHeight;

            double maxWidth = screenWidth / boards.length - 50;
            double maxHeight = screenHeight - 50;
            double widthRatio = maxWidth / desiredWidth;
            double heightRatio = maxHeight / desiredHeight;
            double scale = Math.min(widthRatio, heightRatio);

            if (scale < 1) cellSize = Math.max(16, Math.floor(cellSize * scale));

            board.setCellSize(cellSize);
            board.getCanvas().setWidth(COLS * cellSize);
            board.getCanvas().setHeight(ROWS * cellSize);
            board.redraw();
        }
    }

    // ----------------------
    // Resizing helpers
    // ----------------------
    private void requestResizeToDesign() { requestResizeTo(DESIGN_WIDTH, DESIGN_HEIGHT); }

    private void requestResizeTo(double desiredContentWidth, double desiredContentHeight) {
        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        double maxContentW = screen.getWidth() * SCREEN_USAGE;
        double maxContentH = screen.getHeight() * SCREEN_USAGE;
        double scale = Math.min(Math.min(maxContentW / desiredContentWidth, maxContentH / desiredContentHeight), 1.0);
        double targetContentW = Math.max(Math.floor(desiredContentWidth * scale), 320);
        double targetContentH = Math.max(Math.floor(desiredContentHeight * scale), 240);
        currentAspectRatio = targetContentW / targetContentH;

        double[] deco = windowDecorations();
        animateResizeAndCenter(targetContentW + deco[0], targetContentH + deco[1]);
    }

    private double[] windowDecorations() {
        if (primaryStage.getScene() == null) return new double[]{0, 0};
        double extraW = primaryStage.getWidth() - primaryStage.getScene().getWidth();
        double extraH = primaryStage.getHeight() - primaryStage.getScene().getHeight();
        if (Double.isNaN(extraW) || extraW < 0) extraW = 16;
        if (Double.isNaN(extraH) || extraH < 0) extraH = 39;
        return new double[]{extraW, extraH};
    }

    private void animateResizeAndCenter(double targetStageW, double targetStageH) {
        programmaticResizeInProgress = true;
        double startW = primaryStage.getWidth();
        double startH = primaryStage.getHeight();

        if (Double.isNaN(startW) || Double.isNaN(startH) || startW <= 0 || startH <= 0) {
            primaryStage.setWidth(targetStageW);
            primaryStage.setHeight(targetStageH);
            primaryStage.centerOnScreen();
            programmaticResizeInProgress = false;
            return;
        }

        DoubleProperty animW = new SimpleDoubleProperty(startW);
        DoubleProperty animH = new SimpleDoubleProperty(startH);
        animW.addListener((obs, oldV, newV) -> primaryStage.setWidth(newV.doubleValue()));
        animH.addListener((obs, oldV, newV) -> primaryStage.setHeight(newV.doubleValue()));

        Timeline tl = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(animW, startW), new KeyValue(animH, startH)),
                new KeyFrame(RESIZE_ANIM, new KeyValue(animW, targetStageW), new KeyValue(animH, targetStageH))
        );

        tl.setOnFinished(e -> {
            primaryStage.centerOnScreen();
            Platform.runLater(() -> programmaticResizeInProgress = false);
        });

        tl.play();
    }

    private void installAspectLock(Stage stage) {
        stage.widthProperty().addListener((obs, oldW, newW) -> {
            if (programmaticResizeInProgress) return;
            double desiredH = newW.doubleValue() / currentAspectRatio;
            if (Math.abs(stage.getHeight() - desiredH) > 0.5) {
                programmaticResizeInProgress = true;
                stage.setHeight(desiredH);
                stage.centerOnScreen();
                programmaticResizeInProgress = false;
            }
        });

        stage.heightProperty().addListener((obs, oldH, newH) -> {
            if (programmaticResizeInProgress) return;
            double desiredW = newH.doubleValue() * currentAspectRatio;
            if (Math.abs(stage.getWidth() - desiredW) > 0.5) {
                programmaticResizeInProgress = true;
                stage.setWidth(desiredW);
                stage.centerOnScreen();
                programmaticResizeInProgress = false;
            }
        });
    }

    private void applyStyles(Scene scene) {
        var cssUrl = SceneManager.class.getResource("/assets/css/style.css");
        if (cssUrl != null) scene.getStylesheets().add(cssUrl.toExternalForm());
    }
}
