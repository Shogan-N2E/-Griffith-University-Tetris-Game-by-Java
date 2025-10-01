package ui;

import config.GameConfig;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

import logic.Game;
import logic.ScoreManager;
import audio.AudioManager;

import java.util.HashMap;
import java.util.Map;

/**
 * SceneManager
 * - Dynamic sizing: the window uses up to SCREEN_USAGE of the display; the foreground
 *   content uses global auto-fit scaling so it never overflows or disappears.
 * - Restores the design size when returning to the main menu.
 */
public class SceneManager {

    private final Stage primaryStage;
    private final ScoreManager scoreManager;
    private final Map<Integer, GameBoard> gameBoards = new HashMap<>();

    private final AudioManager audio = AudioManager.getInstance();

    // Keep a handle to the current game & audio label for global controls
    private Game currentGame = null;
    private Label audioStatusLabel = null;

    private static final double DESIGN_WIDTH = 1024;
    private static final double DESIGN_HEIGHT = 900;
    private double currentAspectRatio = DESIGN_WIDTH / DESIGN_HEIGHT;
    private boolean splashShown = false;
    private boolean programmaticResizeInProgress = false;

    /** Max fraction of the screen that the scene content should occupy */
    private static final double SCREEN_USAGE = 0.95;

    /** Duration of the resize animation */
    private static final Duration RESIZE_ANIM = Duration.millis(160);

    /** Heuristics for cell-size math */
    private static final double CONTROL_WIDTH_EST = 260;
    private static final double OTHER_HEIGHT_EST = 170;
    private static final double H_PADDING = 40;

    /** Cell size bounds for the playfield (avoid extremes) */
    private static final double MIN_CELL = 16;
    private static final double MAX_CELL = 56;

    /** Global auto-fit scaling bounds (avoid overly small or blurry/huge UI) */
    private static final double MIN_GLOBAL_SCALE = 0.6;
    private static final double MAX_GLOBAL_SCALE = 1.25;

    private ExitOverlay exitOverlay; // single shared exit overlay

    public SceneManager(Stage stage, int numPlayers) {
        this.primaryStage = stage;
        this.scoreManager = new ScoreManager(numPlayers);
        this.primaryStage.setResizable(true);
        this.primaryStage.setTitle("Tetris Game");
        installAspectLock(primaryStage);
    }

    // ----------------------
    // GameBoard management
    // ----------------------
    public void unregisterGameBoard(int playerIndex) { gameBoards.remove(playerIndex); }
    public GameBoard getGameBoard(int playerIndex) { return gameBoards.get(playerIndex); }
    public ScoreManager getScoreManager() { return scoreManager; }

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
        stopMusicIfPlaying(); // Stop music when leaving gameplay
        currentGame = null;
        SplashScreen splash = new SplashScreen(primaryStage, this::showMainScreen);
        primaryStage.setScene(splash.getScene());
        primaryStage.setTitle("Tetris - Splash");
        requestResizeToDesign();
    }

    public void showMainScreen() {
        stopMusicIfPlaying(); // Stop music when leaving gameplay
        currentGame = null;
        MainScreen start = new MainScreen(
                () -> showPlayScreen(GameConfig.getInstance()),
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
        stopMusicIfPlaying(); // Stop music when leaving gameplay

        int numPlayers = config.isExtendMode() ? 2 : 1;

        String[] playerTypes = new String[numPlayers];
        playerTypes[0] = config.getPlayerOneType();
        if (numPlayers == 2) {
            playerTypes[1] = (config.getPlayerTwoType() == null || config.getPlayerTwoType().isBlank())
                    ? "Human" : config.getPlayerTwoType();
        }

        ScoreManager sm = this.scoreManager;
        GameBoard[] boards = new GameBoard[numPlayers];
        ControlPanel[] panels = new ControlPanel[numPlayers];

        // ----- Root container: StackPane (background + foreground scale layer)
        StackPane rootPane = new StackPane();

        // Background
        Pane background = new Pane();
        background.setId("play-background");
        rootPane.getChildren().add(background);

        // Foreground: title/audio status + board(s) + bottom buttons
        VBox rootContainer = new VBox(15);
        rootContainer.setAlignment(Pos.TOP_CENTER);
        rootContainer.getStyleClass().add("play-content");

        // Top
        Text playText = new Text("PLAY");
        playText.getStyleClass().add("play-label");
        playText.setFill(Color.web("#4CAF50"));
        playText.setStroke(Color.WHITE);
        playText.setStrokeWidth(2);

        // Keep a reference so S/M keypresses can update this label
        audioStatusLabel = new Label();
        audioStatusLabel.getStyleClass().add("audio-status-label");
        updateAudioStatusLabel();

        rootContainer.getChildren().addAll(playText, audioStatusLabel);

        // Middle: board area
        HBox allPlayers;
        if (numPlayers == 1) {
            boards[0] = new GameBoard(0, sm, this);
            panels[0] = boards[0].getControlPanel();
            gameBoards.put(0, boards[0]);

            VBox playerFrame = new VBox(boards[0].getRoot());
            playerFrame.getStyleClass().add("player-frame");

            allPlayers = new HBox(playerFrame);
            allPlayers.setAlignment(Pos.CENTER);
        } else {
            boards[0] = new GameBoard(0, sm, this);
            boards[1] = new GameBoard(1, sm, this);
            panels[0] = boards[0].getControlPanel();
            panels[1] = boards[1].getControlPanel();
            gameBoards.put(0, boards[0]);
            gameBoards.put(1, boards[1]);

            VBox playerFrame1 = new VBox(boards[0].getRoot()); playerFrame1.getStyleClass().add("player-frame");
            VBox playerFrame2 = new VBox(boards[1].getRoot()); playerFrame2.getStyleClass().add("player-frame");

            allPlayers = new HBox(20, playerFrame1, playerFrame2);
            allPlayers.setAlignment(Pos.CENTER);
        }
        rootContainer.getChildren().add(allPlayers);

        // Bottom: Back + author
        Button backBtn = new Button("Back");
        backBtn.getStyleClass().add("back-button");
        backBtn.setOnAction(e -> {
            if (currentGame != null) {
                currentGame.pauseAllPlayers();   // pause everyone
                exitOverlay.setVisible(true);    // show shared exit overlay
            }
        });
        Label authorLabel = new Label("Author: PG1"); authorLabel.getStyleClass().add("author-label");
        VBox bottomBox = new VBox(6, backBtn, authorLabel); bottomBox.setAlignment(Pos.CENTER);
        rootContainer.getChildren().add(bottomBox);

        // Wrap the foreground content in a Group for global scaling
        Group scaleGroup = new Group(rootContainer);
        StackPane.setAlignment(scaleGroup, Pos.CENTER);

        // Shared ExitOverlay (only once, above everything else)
        exitOverlay = new ExitOverlay();
        exitOverlay.setVisible(false);

        rootPane.getChildren().addAll(scaleGroup, exitOverlay);

        exitOverlay.setOnYes(() -> {
            exitOverlay.setVisible(false);
            if (currentGame != null) currentGame.showScoresIfTopTenOnExit();
            showMainScreen();
        });
        exitOverlay.setOnNo(() -> {
            exitOverlay.setVisible(false);
            if (currentGame != null) currentGame.resumeAllPlayers();
        });

        // Scene
        Scene scene = new Scene(rootPane, 1000, 800);
        applyStyles(scene);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Tetris - Play");
        primaryStage.show();

        // Create Game (keep a field reference for pause toggling)
        Game game = new Game(boards, panels, config, playerTypes);
        for (GameBoard b : boards) if (b != null) b.setGameWithControls(game);
        game.start();
        this.currentGame = game;

        // Key binding: handle global S/M/P here, otherwise forward to boards (movement)
        scene.addEventHandler(javafx.scene.input.KeyEvent.KEY_PRESSED, e -> {
            switch (e.getCode()) {
                case S -> {
                    audio.toggleSound();
                    updateAudioStatusLabel();
                    e.consume();
                }
                case M -> {
                    audio.toggleMusic();
                    updateAudioStatusLabel();
                    if (audio.isMusicOn()) audio.startMusic(); else audio.stopMusic();
                    e.consume();
                }
                case P -> {
                    togglePauseAllPlayers();
                    e.consume();
                }
                default -> {
                    for (GameBoard b : boards) if (b != null) b.forwardKeyPress(e);
                }
            }
        });

        // 1) First, choose a suitable cell size based on available screen budget (can scale up/down)
        Platform.runLater(() -> {
            resizeBoardsByScreen(boards);
            // 2) Then apply global auto-fit scaling so everything stays fully visible
            setupAutoFit(rootPane, scaleGroup);
        });

        // Focus
        if (boards.length > 0 && boards[0] != null) boards[0].requestKeyFocus();

        if (audio.isMusicOn()) audio.startMusic();
    }

    public void showConfigurationScreen() {
        stopMusicIfPlaying(); // Stop music when leaving gameplay
        currentGame = null;
        ConfigurationScreen config = new ConfigurationScreen(this);
        Scene scene = new Scene(config.getRoot());
        applyStyles(scene);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Tetris - Configuration");
        requestResizeToDesign(); // reset to design size on entering config; preview may override later
    }

    public void showHighScoreScreen() {
        stopMusicIfPlaying(); // Stop music when leaving gameplay
        currentGame = null;
        HighScoreScreen highScore = new HighScoreScreen(scoreManager, this::showMainScreen);
        Scene scene = new Scene(highScore.getRoot());
        applyStyles(scene);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Tetris - High Scores");
        requestResizeToDesign();
    }

    // ----------------------
    // Global controls (helpers)
    // ----------------------

    /** Update the “Music / Sound” label from AudioManager state. */
    private void updateAudioStatusLabel() {
        if (audioStatusLabel != null) {
            audioStatusLabel.setText("Music: " + (audio.isMusicOn() ? "On" : "Off")
                    + "  Sound: " + (audio.isSoundOn() ? "On" : "Off"));
        }
    }

    /** Toggle pause for all active players and sync each board's pause overlay. */
    private void togglePauseAllPlayers() {
        if (currentGame == null) return;
        for (Map.Entry<Integer, GameBoard> entry : gameBoards.entrySet()) {
            int idx = entry.getKey();
            GameBoard gb = entry.getValue();
            currentGame.togglePause(idx);
            if (gb != null && gb.getPauseOverlay() != null) {
                gb.getPauseOverlay().setVisible(currentGame.isPaused(idx));
            }
        }
    }

    private void stopMusicIfPlaying() {
        if (audio.isMusicOn()) {
            audio.stopMusic();
        }
    }

    // ----------------------
    // Core: board sizing & global auto-fit scaling
    // ----------------------

    /** Compute cell size from screen budget (up or down) and apply per board. */
    private void resizeBoardsByScreen(GameBoard[] boards) {
        if (boards == null || boards.length == 0) return;

        Rectangle2D vb = Screen.getPrimary().getVisualBounds();
        double screenW = vb.getWidth();
        double screenH = vb.getHeight();
        int players = boards.length;

        for (GameBoard board : boards) {
            if (board == null) continue;
            int COLS = board.getCols();
            int ROWS = board.getRows();

            double maxContentW = screenW * SCREEN_USAGE;
            double maxContentH = screenH * SCREEN_USAGE;
            double maxPerBoardW = (maxContentW / players) - 50;
            double maxH = maxContentH - 50;

            double maxCellByW = (maxPerBoardW - CONTROL_WIDTH_EST - H_PADDING) / COLS;
            double maxCellByH = (maxH - OTHER_HEIGHT_EST) / ROWS;
            double candidate = Math.floor(Math.min(maxCellByW, maxCellByH));
            if (Double.isNaN(candidate) || candidate <= 0) candidate = MIN_CELL;
            double targetCell = Math.max(MIN_CELL, Math.min(MAX_CELL, candidate));

            board.setCellSize(targetCell);
            board.getCanvas().setWidth(COLS * targetCell);
            board.getCanvas().setHeight(ROWS * targetCell);
            board.redraw();
        }
    }

    /** Install global auto-fit: scale the whole scaleGroup when window or content size changes. */
    private void setupAutoFit(StackPane viewport, Group scaleGroup) {
        // Apply once after first layout
        Platform.runLater(() -> applyAutoFit(viewport, scaleGroup));

        // Listen for window changes
        viewport.widthProperty().addListener((o, ov, nv) -> applyAutoFit(viewport, scaleGroup));
        viewport.heightProperty().addListener((o, ov, nv) -> applyAutoFit(viewport, scaleGroup));

        // Listen for content layout changes (e.g., 1P/2P switch, rows/cols changed)
        scaleGroup.layoutBoundsProperty().addListener((o, ov, nv) -> applyAutoFit(viewport, scaleGroup));
    }

    /** Compute and apply scaling + centering. */
    private void applyAutoFit(StackPane viewport, Group scaleGroup) {
        Bounds content = scaleGroup.getLayoutBounds();
        double vw = Math.max(1, viewport.getWidth());
        double vh = Math.max(1, viewport.getHeight());
        double cw = Math.max(1, content.getWidth());
        double ch = Math.max(1, content.getHeight());

        // Compute the fit scale
        double target = computeFitScale(vw, vh, cw, ch);
        scaleGroup.setScaleX(target);
        scaleGroup.setScaleY(target);

        // Center (StackPane + Group are centered; this ensures minX/minY offsets are neutralized)
        double dx = -content.getMinX() * target;
        double dy = -content.getMinY() * target;
        scaleGroup.setTranslateX(dx);
        scaleGroup.setTranslateY(dy);

        // Update aspect ratio to reflect the effective content area
        double desiredContentW = Math.min(vw, cw * target);
        double desiredContentH = Math.min(vh, ch * target);
        currentAspectRatio = desiredContentW / desiredContentH;
    }

    /** Compute uniform scale to fit content into viewport (bounded to avoid extremes/blurriness). */
    private double computeFitScale(double vw, double vh, double cw, double ch) {
        double sx = (vw * SCREEN_USAGE) / cw;
        double sy = (vh * SCREEN_USAGE) / ch;
        double s = Math.min(sx, sy);
        if (Double.isNaN(s) || s <= 0) s = 1.0;
        return Math.max(MIN_GLOBAL_SCALE, Math.min(MAX_GLOBAL_SCALE, s));
    }

    // ----------------------
    // Misc: window sizing utilities & styles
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
        animW.addListener((obs, ov, nv) -> primaryStage.setWidth(nv.doubleValue()));
        animH.addListener((obs, ov, nv) -> primaryStage.setHeight(nv.doubleValue()));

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