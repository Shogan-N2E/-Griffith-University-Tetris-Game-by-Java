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
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;
import logic.Game;
import logic.ScoreManager;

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

    // ----------------------
    // Constructor
    // ----------------------
    public SceneManager(Stage stage, int numPlayers) {
        this.primaryStage = stage;
        this.scoreManager = new ScoreManager(numPlayers);
        this.primaryStage.setResizable(true);
        this.primaryStage.setTitle("Tetris Game");
        installAspectLock(primaryStage);
    }

    public ScoreManager getScoreManager() {
        return scoreManager;
    }

    /** Public getter for individual GameBoard */
    public GameBoard getGameBoard(int playerIndex) {
        return gameBoards.get(playerIndex);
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
                this::showPlayScreen,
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

    public void showPlayScreen() {
        GameConfig config = GameConfig.getInstance();
        String[] playerTypes = new String[]{config.getPlayerOneType(), config.getPlayerTwoType()};

        GameBoard[] boards = new GameBoard[playerTypes.length];
        ControlPanel[] panels = new ControlPanel[playerTypes.length];

        for (int i = 0; i < playerTypes.length; i++) {
            boards[i] = new GameBoard(i, this);
            panels[i] = new ControlPanel(i);
            panels[i].setPlayerType(playerTypes[i]);
            panels[i].setInitialLevel(config.getInitialLevel());

            gameBoards.put(i, boards[i]);
        }

        Game game = new Game(boards, panels, config, playerTypes);

        HBox gameArea = new HBox(20);
        gameArea.setAlignment(Pos.CENTER);
        for (int i = 0; i < playerTypes.length; i++) {
            VBox boardWithPanel = new VBox(10, boards[i].getRoot(), panels[i]);
            boardWithPanel.setAlignment(Pos.TOP_CENTER);
            gameArea.getChildren().add(boardWithPanel);

            boards[i].adjustWindowSize();
        }

        Scene scene = new Scene(gameArea, 1200, 700);
        applyStyles(scene);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Multiplayer Tetris");

        scene.setOnKeyPressed(event -> {
            for (int i = 0; i < playerTypes.length; i++) {
                boards[i].forwardKeyPress(event);
            }
        });

        Platform.runLater(() -> {
            for (GameBoard board : boards) board.requestKeyFocus();
        });

        primaryStage.show();
        game.start();
        Platform.runLater(() -> requestResizeToMatch(gameArea));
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
    // Resizing helpers
    // ----------------------
    private void requestResizeTo(double desiredContentWidth, double desiredContentHeight) {
        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        double maxContentW = screen.getWidth() * SCREEN_USAGE;
        double maxContentH = screen.getHeight() * SCREEN_USAGE;

        double scale = Math.min(Math.min(maxContentW / desiredContentWidth, maxContentH / desiredContentHeight), 1.0);
        double targetContentW = Math.max(Math.floor(desiredContentWidth * scale), 320);
        double targetContentH = Math.max(Math.floor(desiredContentHeight * scale), 240);

        currentAspectRatio = targetContentW / targetContentH;

        double[] deco = windowDecorations();
        double targetStageW = targetContentW + deco[0];
        double targetStageH = targetContentH + deco[1];

        animateResizeAndCenter(targetStageW, targetStageH);
    }

    private void requestResizeToMatch(Pane contentRoot) {
        contentRoot.applyCss();
        contentRoot.layout();

        double w = contentRoot.prefWidth(-1);
        double h = contentRoot.prefHeight(-1);

        if (Double.isNaN(w) || w <= 0) w = contentRoot.getWidth();
        if (Double.isNaN(h) || h <= 0) h = contentRoot.getHeight();
        if (Double.isNaN(w) || w <= 0) w = DESIGN_WIDTH;
        if (Double.isNaN(h) || h <= 0) h = DESIGN_HEIGHT;

        requestResizeTo(w, h);
    }

    private void requestResizeToDesign() {
        requestResizeTo(DESIGN_WIDTH, DESIGN_HEIGHT);
    }

    private void applyStyles(Scene scene) {
        var cssUrl = SceneManager.class.getResource("/assets/css/style.css");
        if (cssUrl != null) scene.getStylesheets().add(cssUrl.toExternalForm());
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
}
