package ui;

import config.GameConfig;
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
import javafx.scene.input.KeyEvent;
import javafx.application.Platform;
import logic.Game;
import logic.Tetromino;
import audio.AudioManager;
import logic.ScoreManager;

public class GameBoard {

    // Define a fixed cell size
    private static final double CELL_SIZE = 22; // 22 pixels per square cell

    private final int COLS;
    private final int ROWS;

    private VBox root;
    private Canvas gameCanvas;

    private boolean[][] board;
    private boolean[][] tempBoard;

    private ControlPanel controlPanel;
    private ExitOverlay exitOverlay;

    private StackPane layer;
    private StackPane pauseOverlay;
    private Text pauseText;

    private Game game;
    private boolean pausedByBack = false;

    private Label audioStatus;

    public void requestKeyFocus() {
        this.layer.requestFocus(); // or whichever Pane you attach the InputHandler to
    }

    public GameBoard() {
        GameConfig config = GameConfig.getInstance();
        COLS = config.getFieldWidth();
        ROWS = config.getFieldHeight();

        board = new boolean[ROWS][COLS];
        tempBoard = new boolean[ROWS][COLS];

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

        // Music and Sound status
        audioStatus = new Label();
        audioStatus.getStyleClass().add("audio-status-label");
        updateAudioStatusLabel(); // initial text

        Label authorLabel = new Label("Author: PG1");
        authorLabel.getStyleClass().add("author-label");

        // Canvas
        gameCanvas = new Canvas(COLS * CELL_SIZE, ROWS * CELL_SIZE);
        StackPane canvasWrapper = new StackPane(gameCanvas);
        canvasWrapper.getStyleClass().add("game-canvas-wrapper");
        gameCanvas.getStyleClass().add("game-canvas");
        drawGrid();

        // --- PAUSE OVERLAY ---
        pauseOverlay = new StackPane();
        pauseOverlay.setPickOnBounds(false);  // allow clicks to pass through
        pauseOverlay.setVisible(false);       // hidden initially

        pauseText = new Text("Game Paused. \nPress P key to continue.");
        pauseText.getStyleClass().add("paused-message");
        pauseOverlay.getChildren().add(pauseText);

        // Add pause overlay on top of canvas
        canvasWrapper.getChildren().add(pauseOverlay);

        // Control panel
        controlPanel = new ControlPanel();

        // --- LINK INITIAL SETTINGS FROM CONFIG TO CONTROL PANEL ---
        controlPanel.setLevel(config.getInitialLevel());
        controlPanel.setInitialLevel(config.getInitialLevel());
        controlPanel.setPlayerType(config.getPlayerOneType());

        // Back button
        Button backBtn = new Button("Back");
        backBtn.getStyleClass().add("back-button");
        backBtn.setOnAction(e -> onBackPressed());

        // Exit overlay
        exitOverlay = new ExitOverlay(
                () -> { // Yes button
                    exitOverlay.setVisible(false);

                    // Only check score if game is not over
                    if (game != null && !game.isGameOver()) {
                        game.showScoreIfTopTen();
                    }

                    // Return to main screen
                    SceneManager.showMainScreen();
                },
                () -> { // No button
                    exitOverlay.setVisible(false);
                    if (pausedByBack && game != null) {
                        game.resumeGame();
                        pausedByBack = false;
                    }
                }
        );
        exitOverlay.setVisible(false);

        enableExitDrag();

        // Assemble UI Layout
        StackPane controlPanelWrapper = new StackPane(controlPanel);
        controlPanelWrapper.getStyleClass().add("control-panel-wrapper");

        HBox gameContent = new HBox(0, canvasWrapper, controlPanelWrapper);
        gameContent.setAlignment(Pos.CENTER);

        VBox content = new VBox(10, playText, audioStatus, gameContent, backBtn, authorLabel);
        content.getStyleClass().add("gameboard-root");

        layer.getChildren().addAll(content, exitOverlay);

        // Responsive resizing
        layer.widthProperty().addListener((obs, oldW, newW) -> resizeCanvas(layer));
        layer.heightProperty().addListener((obs, oldH, newH) -> resizeCanvas(layer));

        layer.setFocusTraversable(true);
        layer.requestFocus();

        root = new VBox(layer);
    }

    public void setGameWithControls(Game game) {
        setGame(game); // existing binding stuff

        // Make sure the layer can receive focus and immediately request it
        layer.setFocusTraversable(true);
        Platform.runLater(layer::requestFocus);
    }

    public void forwardKeyPress(KeyEvent event) {
        if (game == null || event.isConsumed()) return;

        switch (event.getCode()) {
            case A, LEFT -> game.moveTetrominoLeft();
            case D, RIGHT -> game.moveTetrominoRight();
            case SPACE, DOWN -> game.moveTetrominoDown();
            case W, UP -> game.rotateTetromino();
            case P -> {
                game.togglePause();
                pauseOverlay.setVisible(game.isPaused());
            }
            case M -> {
                game.toggleMusic();
                updateAudioStatusLabel();
            }
            case S -> {
                game.toggleSound();
                updateAudioStatusLabel();
            }
        }

        event.consume();
    }

    public void setGame(Game game) {
        this.game = game;

        if (game != null && game.getScoreManager() != null && controlPanel != null) {
            ScoreManager sm = game.getScoreManager();

            // Live bindings (playerIndex = 0 for single-player)
            controlPanel.bindScore(sm.scoreProperty(0));
            controlPanel.bindLevel(sm.levelProperty(0));
            controlPanel.bindLinesCleared(sm.linesClearedProperty(0));

            // Bind speed to level property
            sm.levelProperty(0).addListener((obs, oldLevel, newLevel) -> {
                double speed = game.calculateSpeedForLevel(newLevel.intValue());
                controlPanel.setSpeed(speed);
            });

            // Initialize speed display at start
            controlPanel.setSpeed(game.calculateSpeedForLevel(sm.getCurrentLevel(0)));
        }

        //Always sync audioStatus with current AudioManager
        updateAudioStatusLabel();
    }

    /** BACK BUTTON HANDLING */
    private void onBackPressed() {
        if (game == null) return;

        if (!game.isGameOver()) {
            // Game playing or paused -> show exit overlay
            if (!game.isPaused()) {
                game.pauseGame(true);
                pausedByBack = true;
            } else {
                pausedByBack = false;
            }

            exitOverlay.setVisible(true);
            exitOverlay.toFront();
        } else {
            // Game is over -> always check for top score
            game.showScoreIfTopTen(); // <-- remove isGameOver check inside
            SceneManager.showMainScreen();
        }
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
        // Keep canvas size based on rows and cols
        gameCanvas.setWidth(COLS * CELL_SIZE);
        gameCanvas.setHeight(ROWS * CELL_SIZE);
        redraw();
    }

    /** PUBLIC GETTERS */
    public VBox getRoot() { return root; }
    public ControlPanel getControlPanel() { return controlPanel; }

    /** RENDERING */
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

        for (int r = 0; r <= ROWS; r++) {
            gc.strokeLine(0, r * CELL_SIZE, COLS * CELL_SIZE, r * CELL_SIZE);
        }
        for (int c = 0; c <= COLS; c++) {
            gc.strokeLine(c * CELL_SIZE, 0, c * CELL_SIZE, ROWS * CELL_SIZE);
        }
    }

    private void drawBoard() {
        GraphicsContext gc = gameCanvas.getGraphicsContext2D();
        gc.setFill(Color.BLUE);

        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                if (board[r][c])
                    gc.fillRect(c * CELL_SIZE + 1, r * CELL_SIZE + 1, CELL_SIZE - 2, CELL_SIZE - 2);
    }

    private void drawTempBoard() {
        GraphicsContext gc = gameCanvas.getGraphicsContext2D();
        gc.setFill(Color.RED);

        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                if (tempBoard[r][c])
                    gc.fillRect(c * CELL_SIZE + 1, r * CELL_SIZE + 1, CELL_SIZE - 2, CELL_SIZE - 2);
    }

    // Optional: helper to dynamically update rows/cols during runtime
    public void updateGridSize(int cols, int rows) {
        if (cols != COLS || rows != ROWS) {
            board = new boolean[rows][cols];
            tempBoard = new boolean[rows][cols];
            gameCanvas.setWidth(cols * CELL_SIZE);
            gameCanvas.setHeight(rows * CELL_SIZE);
            redraw();
        }
    }

    /** Board manipulation */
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

    /** Flash animation for cleared lines (unchanged) */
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
                    for (int c = 0; c < COLS; c++) gc.fillRect(c * cellWidth + 1, r * cellHeight + 1, cellWidth - 2, cellHeight - 2);
                }
            }));
        }
        timeline.setOnFinished(e -> callback.run());
        timeline.play();
    }

    /** Update audioStatus label text */
    public void updateAudioStatusLabel() {
        AudioManager audio = AudioManager.getInstance();
        audioStatus.setText("Music: " + (audio.isMusicOn() ? "On" : "Off")
                + "  Sound: " + (audio.isSoundOn() ? "On" : "Off"));
    }
}
