package ui;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.KeyCode;
import logic.Tetromino;

public class GameBoard {
    // GAMEBOARD DIMENSIONS
    public static final int COLS = 10;
    public static final int ROWS = 20;

    private static final double MAX_CANVAS_WIDTH = 400;
    private static final double MAX_CANVAS_HEIGHT = 600;

    // CORE UI ELEMENTS
    private VBox root;
    private Canvas gameCanvas;

    // GAME STATE ARRAYS
    private boolean[][] board = new boolean[ROWS][COLS];
    private boolean[][] tempBoard = new boolean[ROWS][COLS];

    // OVERLAYS AND CONTROL PANELS
    private PauseOverlay pauseOverlay;
    private ControlPanel controlPanel;
    private ExitOverlay exitOverlay;

    // STATE FLAGS
    private boolean pausedByBack = false;
    private boolean isPaused = false;

    private StackPane layer;

    // GAME LOOP
    private Timeline gameTimeline;

    public GameBoard() {
        layer = new StackPane();

        // Background
        Image backgroundImage = new Image(getClass().getResource("/assets/images/PlayBackground.jpeg").toExternalForm());
        ImageView backgroundView = new ImageView(backgroundImage);
        backgroundView.setPreserveRatio(false);
        backgroundView.setEffect(new GaussianBlur(15));
        backgroundView.getStyleClass().add("background-image");
        backgroundView.fitWidthProperty().bind(layer.widthProperty());
        backgroundView.fitHeightProperty().bind(layer.heightProperty());
        layer.getChildren().add(backgroundView);

        // Labels
        Text playText = new Text("PLAY");
        playText.getStyleClass().add("play-label");
        playText.setFill(Color.web("#4CAF50"));
        playText.setStroke(Color.WHITE);
        playText.setStrokeWidth(2);

        Label authorLabel = new Label("Author: PG1");
        authorLabel.getStyleClass().add("author-label");

        // Canvas
        gameCanvas = new Canvas(MAX_CANVAS_WIDTH, MAX_CANVAS_HEIGHT);
        StackPane canvasWrapper = new StackPane(gameCanvas);
        canvasWrapper.getStyleClass().add("game-canvas-wrapper");
        gameCanvas.getStyleClass().add("game-canvas");
        drawGrid();

        // Control panel
        controlPanel = new ControlPanel();

        // Back button
        Button backBtn = new Button("Back");
        backBtn.getStyleClass().add("back-button");
        backBtn.setOnAction(e -> onBackPressed());

        // Pause overlay
        pauseOverlay = new PauseOverlay(
                () -> SceneManager.showMainScreen(),
                () -> {
                    pauseOverlay.setVisible(false);
                    isPaused = true;
                    controlPanel.showMessage("Game paused.\nPress \"P\" to continue.");
                }
        );
        pauseOverlay.setVisible(false);

        // Exit overlay
        exitOverlay = new ExitOverlay(
                () -> {
                    exitOverlay.setVisible(false);
                    SceneManager.showMainScreen();
                },
                () -> {
                    exitOverlay.setVisible(false);
                    if (pausedByBack) {
                        // Resume game if Back paused
                        isPaused = false;
                        pausedByBack = false;
                        controlPanel.clearMessage();
                        if (gameTimeline != null) gameTimeline.play();
                    }
                    // Else, keep pause overlay visible if paused via P key
                }
        );
        exitOverlay.setVisible(false);

        // Make Exit dialog movable
        enableExitDrag();

        // Assemble UI Layout
        StackPane controlPanelWrapper = new StackPane(controlPanel);
        controlPanelWrapper.getStyleClass().add("control-panel-wrapper");

        HBox gameContent = new HBox(20, canvasWrapper, controlPanelWrapper);
        gameContent.setAlignment(Pos.CENTER);

        VBox content = new VBox(10, playText, gameContent, backBtn, authorLabel);
        content.getStyleClass().add("gameboard-root");

        layer.getChildren().addAll(content, pauseOverlay, exitOverlay);

        // Responsive resizing
        layer.widthProperty().addListener((obs, oldW, newW) -> resizeCanvas(layer));
        layer.heightProperty().addListener((obs, oldH, newH) -> resizeCanvas(layer));

        layer.setFocusTraversable(true);
        root = new VBox(layer);

        // Initialize game timeline (example: falling blocks tick every 0.5 sec)
        gameTimeline = new Timeline(new KeyFrame(Duration.millis(500), e -> gameTick()));
        gameTimeline.setCycleCount(Timeline.INDEFINITE);
        gameTimeline.play();
    }

    /** BACK BUTTON HANDLING */
    private void onBackPressed() {
        if (!isPaused) {
            // Game is playing: pause it
            isPaused = true;
            pausedByBack = true;

            // Pause the main game loop
            if (gameTimeline != null) {
                gameTimeline.pause();
            }
        } else {
            // Already paused via P key: do not alter paused state
            pausedByBack = false;
        }

        // Show exit dialog on top
        exitOverlay.setVisible(true);
        exitOverlay.toFront();
    }

    /** Make Exit dialog draggable */
    private void enableExitDrag() {
        final Delta dragDelta = new Delta();
        exitOverlay.setOnMousePressed(mouseEvent -> {
            dragDelta.x = exitOverlay.getLayoutX() - mouseEvent.getSceneX();
            dragDelta.y = exitOverlay.getLayoutY() - mouseEvent.getSceneY();
        });
        exitOverlay.setOnMouseDragged(mouseEvent -> {
            exitOverlay.setLayoutX(mouseEvent.getSceneX() + dragDelta.x);
            exitOverlay.setLayoutY(mouseEvent.getSceneY() + dragDelta.y);
        });
    }

    private class Delta { double x, y; }

    /** CANVAS RESIZING */
    private void resizeCanvas(Pane layer) {
        double availableWidth = layer.getWidth() / 2;
        double availableHeight = layer.getHeight() - 100;
        if (availableWidth <= 0 || availableHeight <= 0) return;
        double canvasWidth = Math.min(availableWidth, MAX_CANVAS_WIDTH);
        double canvasHeight = Math.min(canvasWidth * 2, Math.min(availableHeight, MAX_CANVAS_HEIGHT));
        if (gameCanvas.getWidth() != canvasWidth || gameCanvas.getHeight() != canvasHeight) {
            gameCanvas.setWidth(canvasWidth);
            gameCanvas.setHeight(canvasHeight);
            redraw();
        }
    }

    /** PUBLIC GETTERS */
    public Pane getRoot() { return root; }
    public ControlPanel getControlPanel() { return controlPanel; }

    /** RENDERING PIPELINE */
    public void redraw() {
        GraphicsContext gc = gameCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, gameCanvas.getWidth(), gameCanvas.getHeight());
        drawGrid();
        drawBoard();
        drawTempBoard();
    }

    private void drawGrid() {
        GraphicsContext gc = gameCanvas.getGraphicsContext2D();
        gc.setStroke(Color.DARKGRAY);
        gc.setLineWidth(1);
        double cellWidth = gameCanvas.getWidth() / COLS;
        double cellHeight = gameCanvas.getHeight() / ROWS;
        for (int i = 0; i <= ROWS; i++) gc.strokeLine(0, i * cellHeight, gameCanvas.getWidth(), i * cellHeight);
        for (int j = 0; j <= COLS; j++) gc.strokeLine(j * cellWidth, 0, j * cellWidth, gameCanvas.getHeight());
    }

    private void drawBoard() {
        GraphicsContext gc = gameCanvas.getGraphicsContext2D();
        gc.setFill(Color.BLUE);
        double cellWidth = gameCanvas.getWidth() / COLS;
        double cellHeight = gameCanvas.getHeight() / ROWS;
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                if (board[r][c]) gc.fillRect(c * cellWidth + 1, r * cellHeight + 1, cellWidth - 2, cellHeight - 2);
    }

    private void drawTempBoard() {
        GraphicsContext gc = gameCanvas.getGraphicsContext2D();
        gc.setFill(Color.RED);
        double cellWidth = gameCanvas.getWidth() / COLS;
        double cellHeight = gameCanvas.getHeight() / ROWS;
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                if (tempBoard[r][c]) gc.fillRect(c * cellWidth + 1, r * cellHeight + 1, cellWidth - 2, cellHeight - 2);
    }

    /** Example game tick (update game state) */
    private void gameTick() {
        if (isPaused) {
            // Game is paused, do nothing
            System.out.println("[GameTick] Paused"); // Debug
            return;
        }
        // Game is running
        System.out.println("[GameTick] Running"); // DEBUG

        // TODO: insert falling block logic here
    }

    /** Board manipulation */
    public boolean[][] getBoard() { return board; }
    public void setBoard(boolean[][] newBoard) {
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                board[r][c] = newBoard[r][c];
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

    /** Flash animation for cleared lines */
    public void flashClearedLines(int[] rows, int count, Runnable callback) {
        if (count <= 0) { callback.run(); return; }

        GraphicsContext gc = gameCanvas.getGraphicsContext2D();
        double cellWidth = gameCanvas.getWidth() / COLS;
        double cellHeight = gameCanvas.getHeight() / ROWS;

        Timeline timeline = new Timeline();
        for (int i = 0; i < 4; i++) {
            int colorIndex = i;
            timeline.getKeyFrames().add(new KeyFrame(Duration.millis(i * 100), e -> {
                gc.setFill(colorIndex % 2 == 0 ? Color.YELLOW : Color.BLUE);
                for (int j = 0; j < count; j++) {
                    int r = rows[j];
                    for (int c = 0; c < COLS; c++) {
                        if (board[r][c]) gc.fillRect(c * cellWidth + 1, r * cellHeight + 1, cellWidth - 2, cellHeight - 2);
                    }
                }
            }));
        }
        timeline.setOnFinished(e -> callback.run());
        timeline.play();
    }

    /** PAUSE CONTROL */
    public void setPauseOverlayVisible(boolean visible) {
        if (pauseOverlay != null) pauseOverlay.setVisible(visible);
        isPaused = visible;
    }

    public PauseOverlay getPauseOverlay() { return pauseOverlay; }

    /** Returns true if the game is currently paused (including Back button pause) */
    public boolean isPaused() {
        return isPaused;
    }
}
