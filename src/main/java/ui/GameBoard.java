package ui;

import config.GameConfig;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Screen;
import javafx.util.Duration;
import logic.Game;
import logic.ScoreManager;
import logic.Tetromino;
import audio.AudioManager;
import logic.HumanPlayerController;

/**
 * GameBoard displays the play area and related UI for a single player.
 * This class preserves the full style/features of the original single-player
 * GameBoard but is parameterized by playerIndex to support two-player mode.
 *
 * Usage:
 *   new GameBoard(playerIndex)  // playerIndex = 0 or 1
 */
public class GameBoard {

    private final SceneManager sceneManager;
    private double cellSize = 22; // default cell size (may be adjusted to fit screen)
    private final int COLS;
    private final int ROWS;

    private final int playerIndex;

    private VBox root;
    private Canvas gameCanvas;

    // board buffers for this board instance
    private boolean[][] board;
    private boolean[][] tempBoard;

    private ControlPanel controlPanel;        // internal panel (preserved)
    private ExitOverlay exitOverlay;

    private StackPane layer;
    private StackPane pauseOverlay;
    private Text pauseText;

    private Game game;
    private boolean pausedByBack = false;

    private Label audioStatus;
    private StackPane controlPanelWrapper;

    // optional human controller reference (created if needed on setGame)
    private HumanPlayerController humanController;

    public GameBoard(int playerIndex, SceneManager sceneManager) {
        this.playerIndex = playerIndex;
        this.sceneManager = sceneManager;

        GameConfig config = GameConfig.getInstance();

        // Board size: enforce limits (same as original)
        int cfgCols = config.getFieldWidth();
        int cfgRows = config.getFieldHeight();
        this.COLS = Math.max(5, Math.min(15, cfgCols));
        this.ROWS = Math.max(15, Math.min(30, cfgRows));

        board = new boolean[ROWS][COLS];
        tempBoard = new boolean[ROWS][COLS];

        layer = new StackPane();

        // Background image with blur (preserve style)
        Image backgroundImage = new Image(getClass().getResource("/assets/images/PlayBackground.jpeg").toExternalForm());
        ImageView backgroundView = new ImageView(backgroundImage);
        backgroundView.setPreserveRatio(false);
        backgroundView.setEffect(new GaussianBlur(15));
        backgroundView.getStyleClass().add("background-image");
        backgroundView.fitWidthProperty().bind(layer.widthProperty());
        backgroundView.fitHeightProperty().bind(layer.heightProperty());
        layer.getChildren().add(backgroundView);

        // Title label
        Text playText = new Text("PLAY");
        playText.getStyleClass().add("play-label");
        playText.setFill(Color.web("#4CAF50"));
        playText.setStroke(Color.WHITE);
        playText.setStrokeWidth(2);

        // Audio status label
        audioStatus = new Label();
        audioStatus.getStyleClass().add("audio-status-label");
        updateAudioStatusLabel();

        Label authorLabel = new Label("Author: PG1");
        authorLabel.getStyleClass().add("author-label");

        // Canvas
        gameCanvas = new Canvas(COLS * cellSize, ROWS * cellSize);
        StackPane canvasWrapper = new StackPane(gameCanvas);
        canvasWrapper.getStyleClass().add("game-canvas-wrapper");
        gameCanvas.getStyleClass().add("game-canvas");
        redraw(); // initial draw

        // Pause overlay (same look and message as before)
        pauseOverlay = new StackPane();
        pauseOverlay.setPickOnBounds(false);
        pauseOverlay.setVisible(false);
        pauseText = new Text("Game Paused. \nPress P key to continue.");
        pauseText.getStyleClass().add("paused-message");
        pauseOverlay.getChildren().add(pauseText);
        canvasWrapper.getChildren().add(pauseOverlay);

        // Control panel (preserved)
        controlPanel = new ControlPanel(playerIndex); // pass player index
        controlPanel.setLevel(config.getInitialLevel());
        controlPanel.setInitialLevel(config.getInitialLevel());

        // For playerIndex, if config provides specific names/types we won't overwrite here;
        // Game (multi) will set control panels passed from SceneManager instead.

        // Back button (preserved behavior)
        Button backBtn = new Button("Back");
        backBtn.getStyleClass().add("back-button");
        backBtn.setOnAction(e -> onBackPressed());

        // Exit overlay (preserved)
        exitOverlay = new ExitOverlay(
                () -> {
                    exitOverlay.setVisible(false);
                    if (game != null) {
                        // Always call the multi-player method
                        game.showScoresIfTopTenOnExit();
                    }
                    sceneManager.showMainScreen();
                },
                () -> {
                    exitOverlay.setVisible(false);
                    if (pausedByBack && game != null) {
                        game.resumeGame(playerIndex);
                        pausedByBack = false;
                    }
                }
        );
        exitOverlay.setVisible(false);
        enableExitDrag();


        // Assemble UI (preserved layout)
        controlPanelWrapper = new StackPane(controlPanel);
        controlPanelWrapper.getStyleClass().add("control-panel-wrapper");
        HBox gameContent = new HBox(0, canvasWrapper, controlPanelWrapper);
        gameContent.setAlignment(Pos.CENTER);
        VBox content = new VBox(10, playText, audioStatus, gameContent, backBtn, authorLabel);
        content.getStyleClass().add("gameboard-root");
        layer.getChildren().addAll(content, exitOverlay);

        layer.setFocusTraversable(true);
        layer.requestFocus();

        root = new VBox(layer);

        // Dynamic resize (preserve)
        Platform.runLater(this::adjustWindowSize);
    }

    /** --- Resize logic preserved from old version --- */
    public void adjustWindowSize() {
        double screenWidth = Screen.getPrimary().getVisualBounds().getWidth();
        double screenHeight = Screen.getPrimary().getVisualBounds().getHeight();

        double controlWidth = 220; // estimated control panel width
        double otherHeight = 160;  // estimated labels/buttons height

        double desiredWidth = COLS * cellSize + controlWidth + 40; // padding
        double desiredHeight = ROWS * cellSize + otherHeight;

        // Shrink cell size if necessary to fit screen
        double maxWidth = screenWidth - 50;
        double maxHeight = screenHeight - 50;
        double widthRatio = maxWidth / desiredWidth;
        double heightRatio = maxHeight / desiredHeight;
        double scale = Math.min(widthRatio, heightRatio);

        if (scale < 1) {
            cellSize = Math.max(16, Math.floor(cellSize * scale));
        }

        gameCanvas.setWidth(COLS * cellSize);
        gameCanvas.setHeight(ROWS * cellSize);
        redraw();
    }

    /** Call this when Game is ready and wants a GameBoard link. */
    public void setGame(Game game) {
        this.game = game;

        // Create a human controller for this player if the game indicates Human type
        try {
            boolean human = false;
            String type = null;
            try { type = game.getPlayerType(playerIndex); } catch (Throwable ignored) {}
            if (type != null) human = "Human".equalsIgnoreCase(type);
            else {
                // fallback to GameConfig
                GameConfig cfg = GameConfig.getInstance();
                if (playerIndex == 0) human = "Human".equalsIgnoreCase(cfg.getPlayerOneType());
                else human = "Human".equalsIgnoreCase(cfg.getPlayerTwoType());
            }

            if (human) {
                // create controller if not yet created
                if (humanController == null) humanController = new HumanPlayerController(game, this, playerIndex);
            }
        } catch (Throwable ignored) {}

        //Bind the proper control panel for this player
        if (game != null) {
            try {
                ScoreManager sm = game.getScoreManager();
                ControlPanel panel = game.getControlPanel(playerIndex); // get from array
                if (sm != null && panel != null) {
                    panel.bindScore(sm.scoreProperty(playerIndex));
                    panel.bindLevel(sm.levelProperty(playerIndex));
                    panel.bindLinesCleared(sm.linesClearedProperty(playerIndex));
                    sm.levelProperty(playerIndex).addListener((obs, oldLevel, newLevel) ->
                            panel.setSpeed(game.calculateSpeedForLevel(newLevel.intValue())));
                    panel.setSpeed(game.calculateSpeedForLevel(sm.getCurrentLevel(playerIndex)));
                }
            } catch (Throwable ignored) { /* keep compatibility w/ variants of Game */ }
        }

        updateAudioStatusLabel();
    }

    /** Backwards-compatible way to start with controls focus */
    public void setGameWithControls(Game game) {
        setGame(game);
        layer.setFocusTraversable(true);
        Platform.runLater(layer::requestFocus);
    }

    /** Forward key presses (keeps old mapping) — maps to playerIndex-aware Game methods */
    public void forwardKeyPress(KeyEvent event) {
        if (game == null || event.isConsumed()) return;
        if (humanController != null) {
            humanController.handleKeyPress(event);
        }
    }

    private void onBackPressed() {
        if (game == null) return;

        try {
            int players = game.getNumPlayers();
            boolean anyRunning = false;

            for (int i = 0; i < players; i++) {
                if (!game.isGameOver(i) && !game.isPaused(i)) {
                    anyRunning = true;
                    break;
                }
            }

            if (anyRunning) {
                for (int i = 0; i < players; i++) {
                    if (!game.isPaused(i)) game.pauseGame(i);
                }
                pausedByBack = true;
                exitOverlay.setVisible(true);
                exitOverlay.toFront();
            } else {
                // No running games, show scores for all players
                game.showScoresIfTopTenOnExit();
                sceneManager.showMainScreen();
            }

        } catch (Throwable t) {
            // fallback: single-player style
            if (!game.isGameOver(playerIndex)) {
                if (!game.isPaused(playerIndex)) {
                    try { game.pauseGame(playerIndex); } catch (Throwable ignored) {}
                    pausedByBack = true;
                } else pausedByBack = false;
                exitOverlay.setVisible(true);
                exitOverlay.toFront();
            } else {
                try { game.showScoresIfTopTenOnExit(); } catch (Throwable ignored) {}
                sceneManager.showMainScreen();
            }
        }
    }

    private void enableExitDrag() {
        final Delta dragDelta = new Delta();
        exitOverlay.setOnMousePressed(e -> {
            dragDelta.x = exitOverlay.getLayoutX() - e.getSceneX();
            dragDelta.y = exitOverlay.getLayoutY() - e.getSceneY();
        });
        exitOverlay.setOnMouseDragged(e -> {
            exitOverlay.setLayoutX(e.getSceneX() + dragDelta.x);
            exitOverlay.setLayoutY(e.getSceneY() + dragDelta.y);
        });
    }

    private class Delta { double x, y; }

    public VBox getRoot() { return root; }
    public ControlPanel getControlPanel() { return controlPanel; }
    public StackPane getPauseOverlay() { return pauseOverlay; }

    public void redraw() {
        GraphicsContext gc = gameCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, gameCanvas.getWidth(), gameCanvas.getHeight());
        drawGrid(gc);
        drawBoard(gc);
        drawTempBoard(gc);
    }

    private void drawGrid(GraphicsContext gc) {
        gc.setStroke(Color.DARKGRAY);
        gc.setLineWidth(1);
        for (int r = 0; r <= ROWS; r++) gc.strokeLine(0, r * cellSize, COLS * cellSize, r * cellSize);
        for (int c = 0; c <= COLS; c++) gc.strokeLine(c * cellSize, 0, c * cellSize, ROWS * cellSize);
    }

    private void drawBoard(GraphicsContext gc) {
        gc.setFill(Color.BLUE);
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                if (board[r][c]) gc.fillRect(c * cellSize + 1, r * cellSize + 1, cellSize - 2, cellSize - 2);
    }

    private void drawTempBoard(GraphicsContext gc) {
        gc.setFill(Color.RED);
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                if (tempBoard[r][c]) gc.fillRect(c * cellSize + 1, r * cellSize + 1, cellSize - 2, cellSize - 2);
    }

    public void setBoard(boolean[][] newBoard) {
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                board[r][c] = (newBoard != null && newBoard[r][c]);
        redraw();
    }

    public void setBlock(int r, int c, boolean value) {
        if (r >= 0 && r < ROWS && c >= 0 && c < COLS) board[r][c] = value;
    }

    public void clearTempBoard() { tempBoard = new boolean[ROWS][COLS]; }

    public void drawTetromino(Tetromino piece, int row, int col) {
        clearTempBoard();
        if (piece == null) return;
        for (int[] block : piece.getBlocks()) {
            int r = row + block[1];
            int c = col + block[0];
            if (r >= 0 && r < ROWS && c >= 0 && c < COLS) tempBoard[r][c] = true;
        }
        redraw();
    }

    public void mergeTetromino(Tetromino piece, int row, int col) {
        if (piece == null) return;
        for (int[] block : piece.getBlocks()) {
            int r = row + block[1];
            int c = col + block[0];
            if (r >= 0 && r < ROWS && c >= 0 && c < COLS) board[r][c] = true;
        }
    }

    public void flashClearedLines(int[] rows, int count, Runnable callback) {
        if (count <= 0) { callback.run(); return; }

        GraphicsContext gc = gameCanvas.getGraphicsContext2D();
        Timeline timeline = new Timeline();
        for (int i = 0; i < 4; i++) {
            int colorIndex = i;
            timeline.getKeyFrames().add(new KeyFrame(Duration.millis(i * 100), e -> {
                gc.setFill(colorIndex % 2 == 0 ? Color.YELLOW : Color.BLUE);
                for (int j = 0; j < count; j++) {
                    int r = rows[j];
                    for (int c = 0; c < COLS; c++)
                        gc.fillRect(c * cellSize + 1, r * cellSize + 1, cellSize - 2, cellSize - 2);
                }
            }));
        }
        timeline.setOnFinished(e -> callback.run());
        timeline.play();
    }

    public void updateAudioStatusLabel() {
        AudioManager audio = AudioManager.getInstance();
        audioStatus.setText("Music: " + (audio.isMusicOn() ? "On" : "Off")
                + "  Sound: " + (audio.isSoundOn() ? "On" : "Off"));
    }

    public void requestKeyFocus() { this.layer.requestFocus(); }

    public double getCanvasWidth() { return COLS * cellSize; }
    public double getCanvasHeight() { return ROWS * cellSize; }

    public HumanPlayerController getHumanController() { return humanController; }
}
