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

public class GameBoard {

    private double cellSize = 22; // default cell size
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
    private StackPane controlPanelWrapper;

    public GameBoard() {
        GameConfig config = GameConfig.getInstance();

        // Enforce board size limits
        int cfgCols = config.getFieldWidth();
        int cfgRows = config.getFieldHeight();
        COLS = Math.max(5, Math.min(15, cfgCols));
        ROWS = Math.max(15, Math.min(30, cfgRows));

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
        redraw();

        // Pause overlay
        pauseOverlay = new StackPane();
        pauseOverlay.setPickOnBounds(false);
        pauseOverlay.setVisible(false);
        pauseText = new Text("Game Paused. \nPress P key to continue.");
        pauseText.getStyleClass().add("paused-message");
        pauseOverlay.getChildren().add(pauseText);
        canvasWrapper.getChildren().add(pauseOverlay);

        // Control panel
        controlPanel = new ControlPanel();
        controlPanel.setLevel(config.getInitialLevel());
        controlPanel.setInitialLevel(config.getInitialLevel());
        controlPanel.setPlayerType(config.getPlayerOneType());

        // Back button
        Button backBtn = new Button("Back");
        backBtn.getStyleClass().add("back-button");
        backBtn.setOnAction(e -> onBackPressed());

        // Exit overlay
        exitOverlay = new ExitOverlay(
                () -> {
                    exitOverlay.setVisible(false);
                    if (game != null && !game.isGameOver()) {
                        game.showScoreIfTopTen();
                    }
                    SceneManager.showMainScreen();
                },
                () -> {
                    exitOverlay.setVisible(false);
                    if (pausedByBack && game != null) {
                        game.resumeGame();
                        pausedByBack = false;
                    }
                }
        );
        exitOverlay.setVisible(false);
        enableExitDrag();

        // Assemble UI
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

        // Resize window to fit board
        Platform.runLater(this::adjustWindowSize);
    }

    /** Adjusts window to fit the board while keeping cell size */
    private void adjustWindowSize() {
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

    public void setGameWithControls(Game game) {
        setGame(game);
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
            case M -> { game.toggleMusic(); updateAudioStatusLabel(); }
            case S -> { game.toggleSound(); updateAudioStatusLabel(); }
        }
        event.consume();
    }

    public void setGame(Game game) {
        this.game = game;
        if (game != null && game.getScoreManager() != null && controlPanel != null) {
            ScoreManager sm = game.getScoreManager();
            controlPanel.bindScore(sm.scoreProperty(0));
            controlPanel.bindLevel(sm.levelProperty(0));
            controlPanel.bindLinesCleared(sm.linesClearedProperty(0));
            sm.levelProperty(0).addListener((obs, oldLevel, newLevel) ->
                    controlPanel.setSpeed(game.calculateSpeedForLevel(newLevel.intValue())));
            controlPanel.setSpeed(game.calculateSpeedForLevel(sm.getCurrentLevel(0)));
        }
        updateAudioStatusLabel();
    }

    private void onBackPressed() {
        if (game == null) return;
        if (!game.isGameOver()) {
            if (!game.isPaused()) {
                game.pauseGame(true);
                pausedByBack = true;
            } else pausedByBack = false;
            exitOverlay.setVisible(true);
            exitOverlay.toFront();
        } else {
            game.showScoreIfTopTen();
            SceneManager.showMainScreen();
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
        for (int r = 0; r <= ROWS; r++) gc.strokeLine(0, r * cellSize, COLS * cellSize, r * cellSize);
        for (int c = 0; c <= COLS; c++) gc.strokeLine(c * cellSize, 0, c * cellSize, ROWS * cellSize);
    }

    private void drawBoard() {
        GraphicsContext gc = gameCanvas.getGraphicsContext2D();
        gc.setFill(Color.BLUE);
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                if (board[r][c]) gc.fillRect(c * cellSize + 1, r * cellSize + 1, cellSize - 2, cellSize - 2);
    }

    private void drawTempBoard() {
        GraphicsContext gc = gameCanvas.getGraphicsContext2D();
        gc.setFill(Color.RED);
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                if (tempBoard[r][c]) gc.fillRect(c * cellSize + 1, r * cellSize + 1, cellSize - 2, cellSize - 2);
    }

    public void setBoard(boolean[][] newBoard) {
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++) board[r][c] = newBoard[r][c];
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
}
