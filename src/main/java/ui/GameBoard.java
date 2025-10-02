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
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.util.Duration;
import logic.Game;
import logic.ScoreManager;
import logic.Tetromino;
import logic.HumanPlayerController;
import logic.Score;

/**
 * GameBoard displays the play area and related UI for a single player.
 * Supports 2-player mode by parameterizing playerIndex.
 * Features: pause overlay, next tetromino preview, audio status, dynamic resizing, exit overlay.
 */
public class GameBoard {
    private final SceneManager sceneManager;
    private double cellSize = 22;
    private final int COLS;
    private final int ROWS;

    private final int playerIndex;
    private final ScoreManager scoreManager;

    private final VBox root;        // top-level container for this GameBoard
    private final StackPane layer;  // holds background + overlays
    private final Canvas gameCanvas;

    private boolean[][] board;
    private boolean[][] tempBoard;

    private final ControlPanel controlPanel;
    private ExitOverlay exitOverlay;

    private final StackPane pauseOverlay;
    private final Text pauseText;

    private Game game;
    private boolean pausedByBack = false;

    private HumanPlayerController humanController;

    private boolean active = true;

    public GameBoard(int playerIndex, ScoreManager scoreManager, SceneManager sceneManager) {
        this.playerIndex = playerIndex;
        this.scoreManager = scoreManager;
        this.sceneManager = sceneManager;

        GameConfig config = GameConfig.getInstance();

        // Board size
        int cfgCols = config.getFieldWidth();
        int cfgRows = config.getFieldHeight();
        this.COLS = Math.max(5, Math.min(15, cfgCols));
        this.ROWS = Math.max(15, Math.min(30, cfgRows));

        board = new boolean[ROWS][COLS];
        tempBoard = new boolean[ROWS][COLS];

        // Top-level layer
        layer = new StackPane();

        // Background
        Image backgroundImage = new Image(getClass().getResource("/assets/images/PlayBackground.jpeg").toExternalForm());
        ImageView backgroundView = new ImageView(backgroundImage);
        backgroundView.setPreserveRatio(false);
        backgroundView.fitWidthProperty().bind(layer.widthProperty());
        backgroundView.fitHeightProperty().bind(layer.heightProperty());
        backgroundView.setEffect(new GaussianBlur(15));
        backgroundView.getStyleClass().add("background-image");
        layer.getChildren().add(backgroundView);

        // Game canvas
        gameCanvas = new Canvas(COLS * cellSize, ROWS * cellSize);
        StackPane canvasWrapper = new StackPane(gameCanvas);
        canvasWrapper.getStyleClass().add("game-canvas-wrapper");
        gameCanvas.getStyleClass().add("game-canvas");
        redraw();

        // Pause overlay
        pauseOverlay = new StackPane();
        pauseOverlay.setPickOnBounds(false);
        pauseOverlay.setVisible(false);
        pauseText = new Text("Game Paused.\nPress P key to continue.");
        pauseText.getStyleClass().add("paused-message");
        pauseOverlay.getChildren().add(pauseText);
        canvasWrapper.getChildren().add(pauseOverlay);

        // Control panel
        controlPanel = new ControlPanel(playerIndex);
        controlPanel.setLevel(config.getInitialLevel());
        controlPanel.setInitialLevel(config.getInitialLevel());
        StackPane controlPanelWrapper = new StackPane(controlPanel);
        controlPanelWrapper.getStyleClass().add("control-panel-wrapper");

        // Board + panel side by side
        HBox gameContent = new HBox(0, canvasWrapper, controlPanelWrapper);
        gameContent.setAlignment(Pos.CENTER);

        // Exit overlay (single instance for all players)
        exitOverlay = new ExitOverlay();
        exitOverlay.setVisible(false);

        // Yes button: show score for all, stop game, go to main screen
        exitOverlay.setOnYes(() -> handleExitYes());

        // No button: resume all paused games
        exitOverlay.setOnNo(() -> handleExitNo());

        // Make overlay draggable
        enableExitDrag();

        // Assemble main content
        layer.getChildren().addAll(gameContent, exitOverlay);

        // Dynamic canvas resizing
        layer.widthProperty().addListener((obs, oldW, newW) -> resizeCanvas());
        layer.heightProperty().addListener((obs, oldH, newH) -> resizeCanvas());

        layer.setFocusTraversable(true);
        layer.requestFocus();

        root = new VBox(layer);
    }

    public void setGame(Game game) {
        this.game = game;
        try {
            boolean human = "Human".equalsIgnoreCase(game.getPlayerType(playerIndex));
            if (human && humanController == null)
                humanController = new HumanPlayerController(game, this, playerIndex);
        } catch (Throwable ignored) {}

        if (game != null) {
            try {
                ScoreManager sm = game.getScoreManager();
                ControlPanel panel = game.getControlPanel(playerIndex);
                if (panel != null && sm != null) {
                    panel.bindScoreManager(sm, playerIndex);
                    sm.levelProperty(playerIndex).addListener((obs, oldL, newL) ->
                            panel.setSpeed(game.calculateSpeedForLevel(newL.intValue())));
                    panel.setSpeed(game.calculateSpeedForLevel(sm.getCurrentLevel(playerIndex)));
                }
            } catch (Throwable ignored) {}
        }
    }

    public void setGameWithControls(Game game) {
        setGame(game);
        layer.setFocusTraversable(true);
        Platform.runLater(layer::requestFocus);
    }

    public void forwardKeyPress(KeyEvent event) {
        if (game == null || event.isConsumed()) return;
        if (humanController != null) humanController.handleKeyPress(event);
    }

    public void onBackPressed() {
        if (game == null) return;

        // Check if overlay is already visible: toggle behavior
        if (exitOverlay.isVisible()) {
            return; // Do nothing if overlay is already showing
        }

        // --- Pause all active games ---
        boolean anyActive = false;
        for (int i = 0; i < game.getNumPlayers(); i++) {
            if (!game.isGameOver(i)) {
                game.pauseGame(i);
                anyActive = true;
            }
        }
        if (!anyActive) {
            sceneManager.showMainScreen();
            return;
        }

        // --- Show single overlay ---
        pausedByBack = true;
        exitOverlay.setVisible(true);
        exitOverlay.toFront();

        // --- Configure Yes/No buttons ---
        exitOverlay.setOnYes(() -> handleExitYes());
        exitOverlay.setOnNo(() -> handleExitNo());
    }

    private void handleExitYes() {
        // --- Check scores for all players ---
        for (int i = 0; i < game.getNumPlayers(); i++) {
            if (!game.isScoreDialogShown(i)
                    && game.getScoreManager().getScore(i) > 0
                    && game.getScoreManager().isTopScore(i)) {
                game.showScoresIfTopTenOnExit();
            }
        }

        // --- Stop/pause all games completely ---
        game.stopGame();

        // --- Hide overlay and go to main screen ---
        exitOverlay.setVisible(false);
        sceneManager.showMainScreen();
    }

    private void handleExitNo() {
        for (int i = 0; i < game.getNumPlayers(); i++) {
            if (!game.isGameOver(i)) game.resumeGame(i);
        }
        pausedByBack = false;
        exitOverlay.setVisible(false);
    }



    public void onGameOver() {
        setActive(false);

        int playerIndex = getPlayerIndex();
        if (scoreManager.isTopScore(playerIndex)) {
            Score.ScoreConfig config = new Score.ScoreConfig(
                    getCols(), getRows(),
                    scoreManager.getInitialLevel(playerIndex),
                    switch (game.getPlayerType(playerIndex)) {
                        case "AI" -> 1;
                        case "External" -> 2;
                        default -> 0;
                    },
                    playerIndex
            );
            ScoreDialog dialog = new ScoreDialog(scoreManager, playerIndex, config);
            dialog.showAndWait();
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

    private static class Delta { double x, y; }

    private void resizeCanvas() {
        gameCanvas.setWidth(COLS * cellSize);
        gameCanvas.setHeight(ROWS * cellSize);
        redraw();
    }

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
        double cellW = gameCanvas.getWidth() / COLS;
        double cellH = gameCanvas.getHeight() / ROWS;
        Timeline tl = new Timeline();
        for (int i = 0; i < 4; i++) {
            int colorIndex = i;
            tl.getKeyFrames().add(new KeyFrame(Duration.millis(i * 100), e -> {
                gc.setFill(colorIndex % 2 == 0 ? Color.YELLOW : Color.BLUE);
                for (int j = 0; j < count; j++) {
                    int r = rows[j];
                    for (int c = 0; c < COLS; c++) gc.fillRect(c * cellW + 1, r * cellH + 1, cellW - 2, cellH - 2);
                }
            }));
        }
        tl.setOnFinished(e -> callback.run());
        tl.play();
    }

    public VBox getRoot() { return root; }
    public ControlPanel getControlPanel() { return controlPanel; }
    public int getCols() { return COLS; }
    public int getRows() { return ROWS; }
    public void setCellSize(double size) { this.cellSize = size; resizeCanvas(); }
    public Canvas getCanvas() { return gameCanvas; }
    public void requestKeyFocus() { layer.requestFocus(); }
    public StackPane getPauseOverlay() { return pauseOverlay; }
    public int getPlayerIndex() { return playerIndex; }
    public void setActive(boolean active) { this.active = active; }
    public boolean isActive() { return active; }
}
