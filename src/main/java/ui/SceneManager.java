package ui;

import config.GameConfig;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;
import logic.Game;
import logic.ScoreManager;
import java.util.HashMap;
import java.util.Map;

/**
 * SceneManager handles switching between screens.
 * This preserves your original dynamic-resize helpers and style-loading.
 * showPlayScreen() creates two GameBoard + two ControlPanel and constructs
 * the multiplayer Game with: new Game(gameBoards, controlPanels, config, playerTypes)
 */
public class SceneManager {

    private static Stage primaryStage;
    private static final ScoreManager scoreManager = new ScoreManager();

    private static final double DESIGN_WIDTH = 1024;
    private static final double DESIGN_HEIGHT = 900;

    private static double currentAspectRatio = DESIGN_WIDTH / DESIGN_HEIGHT;
    private static boolean splashShown = false;
    private static boolean programmaticResizeInProgress = false;

    private static final double SCREEN_USAGE = 0.9;
    private static final Duration RESIZE_ANIM = Duration.millis(160);

    // --- Multiplayer support: store GameBoards by player index ---
    private static final Map<Integer, GameBoard> gameBoards = new HashMap<>();

    /** Register a GameBoard for a specific player index */
    public static void registerGameBoard(int playerIndex, GameBoard board) {
        if (board != null) {
            gameBoards.put(playerIndex, board);
        }
    }

    /** Retrieve the GameBoard for a specific player index */
    public static GameBoard getCurrentGameBoard(int playerIndex) {
        return gameBoards.get(playerIndex);
    }

    /** Optional: remove board when game ends */
    public static void unregisterGameBoard(int playerIndex) {
        gameBoards.remove(playerIndex);
    }

    // ------------------------------------------------------------------------
    // Original SceneManager methods
    // ------------------------------------------------------------------------

    public static void init(Stage stage) {
        primaryStage = stage;
        primaryStage.setResizable(true);
        primaryStage.setTitle("Tetris Game");

        if (!splashShown) {
            splashShown = true;
            showSplashScreen();
        } else {
            showMainScreen();
        }

        primaryStage.show();
        installAspectLock(primaryStage);
        requestResizeToDesign();
    }

    public static void showSplashScreen() {
        SplashScreen splash = new SplashScreen(primaryStage, SceneManager::showMainScreen);
        primaryStage.setScene(splash.getScene());
        requestResizeToDesign();
    }

    public static void showMainScreen() {
        MainScreen start = new MainScreen(
                SceneManager::showPlayScreen,
                SceneManager::showConfigurationScreen,
                SceneManager::showHighScoreScreen,
                Platform::exit
        );
        Scene scene = new Scene(start.getRoot());
        applyStyles(scene);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Tetris - Main Menu");
        requestResizeToDesign();
    }

    public static void showPlayScreen() {
        GameConfig config = GameConfig.getInstance();
        String[] playerTypes = new String[] { config.getPlayerOneType(), config.getPlayerTwoType() };

        GameBoard[] boards = new GameBoard[playerTypes.length];
        ControlPanel[] panels = new ControlPanel[playerTypes.length];

        for (int i = 0; i < playerTypes.length; i++) {
            boards[i] = new GameBoard(i);
            panels[i] = new ControlPanel(i);
            panels[i].setPlayerType(playerTypes[i]);
            panels[i].setInitialLevel(config.getInitialLevel());

            // Register GameBoard for SceneManager access
            registerGameBoard(i, boards[i]);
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

        Stage stage = primaryStage;
        stage.setScene(scene);
        stage.setTitle("Multiplayer Tetris");

        scene.setOnKeyPressed(event -> {
            for (int i = 0; i < playerTypes.length; i++) {
                boards[i].forwardKeyPress(event);
            }
        });

        Platform.runLater(() -> {
            for (GameBoard board : boards) board.requestKeyFocus();
        });

        stage.show();
        game.start();
        Platform.runLater(() -> requestResizeToMatch(gameArea));
    }

    public static void showConfigurationScreen() {
        ConfigurationScreen config = new ConfigurationScreen(SceneManager::showMainScreen);
        Scene scene = new Scene(config.getRoot());
        applyStyles(scene);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Tetris - Configuration");
        requestResizeToDesign();
    }

    public static void showHighScoreScreen() {
        HighScoreScreen highScore = new HighScoreScreen(scoreManager, SceneManager::showMainScreen);
        Scene scene = new Scene(highScore.getRoot());
        applyStyles(scene);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Tetris - High Scores");
        requestResizeToDesign();
    }

    // --- Resizing helpers (preserved) ---
    private static void requestResizeTo(double desiredContentWidth, double desiredContentHeight) {
        if (primaryStage == null || primaryStage.getScene() == null) return;

        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        double maxContentW = screen.getWidth() * SCREEN_USAGE;
        double maxContentH = screen.getHeight() * SCREEN_USAGE;

        double scale = Math.min(Math.min(maxContentW / desiredContentWidth, maxContentH / desiredContentHeight), 1.0);
        double targetContentW = Math.max(Math.floor(desiredContentWidth * scale), 320);
        double targetContentH = Math.max(Math.floor(desiredContentHeight * scale), 240);

        currentAspectRatio = targetContentW / targetContentH;

        double[] deco = windowDecorations(primaryStage);
        double targetStageW = targetContentW + deco[0];
        double targetStageH = targetContentH + deco[1];

        animateResizeAndCenter(targetStageW, targetStageH);
    }

    private static void requestResizeToMatch(Pane contentRoot) {
        if (primaryStage == null || contentRoot == null) return;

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

    private static void requestResizeToDesign() {
        requestResizeTo(DESIGN_WIDTH, DESIGN_HEIGHT);
    }

    private static void applyStyles(Scene scene) {
        var cssUrl = SceneManager.class.getResource("/assets/css/style.css");
        if (cssUrl != null) scene.getStylesheets().add(cssUrl.toExternalForm());
    }

    private static double[] windowDecorations(Stage stage) {
        if (stage.getScene() == null) return new double[]{0, 0};

        double extraW = stage.getWidth() - stage.getScene().getWidth();
        double extraH = stage.getHeight() - stage.getScene().getHeight();

        if (Double.isNaN(extraW) || extraW < 0) extraW = 16;
        if (Double.isNaN(extraH) || extraH < 0) extraH = 39;

        return new double[]{extraW, extraH};
    }

    private static void animateResizeAndCenter(double targetStageW, double targetStageH) {
        if (primaryStage == null) return;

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

    private static void installAspectLock(Stage stage) {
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

    public static Stage getPrimaryStage() { return primaryStage; }
}
