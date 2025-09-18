package logic;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import ui.GameBoard;
import ui.ScoreDialog;
import audio.AudioManager;
import config.GameConfig;

public class Game {

    private final ScoreManager scoreManager;
    private int ROWS;
    private int COLS;
    private final int[][] board;
    private Timeline timeline;
    private final GameBoard gameBoard;

    private Tetromino activePiece;
    private Tetromino nextPiece;
    private int pieceRow;
    private int pieceCol;
    private boolean isPaused = false;
    private boolean isGameOver = false;

    private final AudioManager audio = AudioManager.getInstance();
    private final GameConfig config;

    public Game(GameBoard gameBoard, GameConfig config) {
        this.gameBoard = gameBoard;
        this.gameBoard.setGame(this); // link back
        this.config = config;

        // Initialize board size from config sliders
        this.ROWS = config.getFieldHeight();
        this.COLS = config.getFieldWidth();

        scoreManager = new ScoreManager();
        scoreManager.setInitialLevel(0, config.getInitialLevel()); // player 0
        board = new int[ROWS][COLS];
        resetBoard();
    }

    /** --- Start game --- */
    public void start() {
        isGameOver = false;
        scoreManager.reset(0);
        scoreManager.setInitialLevel(0, config.getInitialLevel());
        resetBoard();

        // Initialize the first activePiece and nextPiece
        nextPiece = TetrominoFactory.createRandomTetromino();
        spawnPieceFromNext(); // sets activePiece and generates new nextPiece

        // Update ControlPanel from GameConfig
        if (gameBoard != null && gameBoard.getControlPanel() != null) {
            gameBoard.getControlPanel().setPlayerType(config.getPlayerOneType());
            gameBoard.getControlPanel().setInitialLevel(config.getInitialLevel());
            gameBoard.getControlPanel().setLevel(scoreManager.getCurrentLevel(0));
            gameBoard.getControlPanel().setLineCleared(scoreManager.getTotalLinesCleared(0));

            // Show first nextPiece using real blocks
            if (nextPiece != null && gameBoard != null && gameBoard.getControlPanel() != null) {
                // Convert Tetromino blocks to Rectangle array with fill color
                Rectangle[] previewBlocks = new Rectangle[nextPiece.getBlocks().length];
                Color color = nextPiece.getColor(); // get tetromino color
                for (int i = 0; i < nextPiece.getBlocks().length; i++) {
                    Rectangle r = new Rectangle(nextPiece.getBlocks()[i][0], nextPiece.getBlocks()[i][1]);
                    r.setFill(color);
                    previewBlocks[i] = r;
                }
                gameBoard.getControlPanel().setNextBlock(
                        nextPiece.getPreviewRectangles(),
                        nextPiece.getBlocks()
                );

            }
        }

        timeline = new Timeline(new KeyFrame(Duration.millis(500), e -> { if (!isPaused) update(); }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();

        // Play background music if enabled
        audio.setMusic(config.isMusicOn());
        audio.setSound(config.isSoundOn());
    }

    /** --- Spawn a new piece from nextPiece --- */
    private void spawnPieceFromNext() {
        activePiece = nextPiece; // current active piece
        pieceRow = 0;
        pieceCol = COLS / 2 - 1;

        // generate new nextPiece
        nextPiece = TetrominoFactory.createRandomTetromino();
        updateNextBlockPreview();

        if (!canMove(pieceRow, pieceCol)) {
            handleGameOver(0);
        }
    }

    private void updateNextBlockPreview() {
        if (gameBoard != null && gameBoard.getControlPanel() != null && nextPiece != null) {
            gameBoard.getControlPanel().setNextBlock(
                    nextPiece.getPreviewRectangles(), // Rectangle[] for preview
                    nextPiece.getBlocks()             // int[][] positions of blocks
            );
        }
    }


    /** --- Lock piece into the board --- */
    private void lockPiece() {
        if (activePiece == null) return;

        for (int[] block : activePiece.getBlocks()) {
            int r = pieceRow + block[1];
            int c = pieceCol + block[0];
            if (r >= 0 && r < ROWS && c >= 0 && c < COLS) board[r][c] = 1;
        }

        if (audio.isSoundOn()) audio.playPiecePlaced();

        boolean[][] boardCopy = new boolean[ROWS][COLS];
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                boardCopy[r][c] = board[r][c] == 1;

        gameBoard.mergeTetromino(activePiece, pieceRow, pieceCol);
        clearFullLines();

        if (isTopReached()) {
            handleGameOver(0);
        } else {
            activePiece = null;
            spawnPieceFromNext();
        }
    }

    /** --- Clear full lines --- */
    private void clearFullLines() {
        int clearedCount = 0;
        int[] clearedRows = new int[ROWS];

        for (int r = ROWS - 1; r >= 0; r--) {
            boolean full = true;
            for (int c = 0; c < COLS; c++) if (board[r][c] == 0) { full = false; break; }
            if (full) {
                clearedRows[clearedCount++] = r;
                for (int row = r; row > 0; row--) System.arraycopy(board[row - 1], 0, board[row], 0, COLS);
                for (int c = 0; c < COLS; c++) board[0][c] = 0;
                r++;
            }
        }

        final boolean[][] boardCopy = new boolean[ROWS][COLS];
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                boardCopy[r][c] = board[r][c] == 1;

        if (clearedCount > 0) {
            if (audio.isSoundOn()) audio.playLineClear();
            final int finalClearedCount = clearedCount;

            gameBoard.flashClearedLines(clearedRows, clearedCount, () -> {
                scoreManager.addClearedLines(0, finalClearedCount);
                gameBoard.setBoard(boardCopy);

                // Update ControlPanel
                gameBoard.getControlPanel().setScore(scoreManager.getScore(0));
                gameBoard.getControlPanel().setLineCleared(scoreManager.getTotalLinesCleared(0));
                gameBoard.getControlPanel().setLevel(scoreManager.getCurrentLevel(0));
            });
        } else {
            gameBoard.setBoard(boardCopy);
        }
    }

    /** --- Movement --- */
    public void moveTetrominoLeft() {
        if (activePiece == null || isPaused) return;
        if (canMove(pieceRow, pieceCol - 1)) { pieceCol--; if (audio.isSoundOn()) audio.playMove(); }
        gameBoard.drawTetromino(activePiece, pieceRow, pieceCol);
    }

    public void moveTetrominoRight() {
        if (activePiece == null || isPaused) return;
        if (canMove(pieceRow, pieceCol + 1)) { pieceCol++; if (audio.isSoundOn()) audio.playMove(); }
        gameBoard.drawTetromino(activePiece, pieceRow, pieceCol);
    }

    public void moveTetrominoDown() {
        if (activePiece == null || isPaused) return;
        if (canMove(pieceRow + 1, pieceCol)) { pieceRow++; if (audio.isSoundOn()) audio.playMove(); }
        else { lockPiece(); }
        gameBoard.drawTetromino(activePiece, pieceRow, pieceCol);
    }

    public void rotateTetromino() {
        if (activePiece == null || isPaused) return;
        int[][] rotated = activePiece.getRotatedBlocks();
        boolean canRotate = true;
        for (int[] block : rotated) {
            int r = pieceRow + block[1];
            int c = pieceCol + block[0];
            if (r < 0 || r >= ROWS || c < 0 || c >= COLS || board[r][c] == 1) { canRotate = false; break; }
        }
        if (canRotate) { activePiece.rotate(); if (audio.isSoundOn()) audio.playMove(); }
        gameBoard.drawTetromino(activePiece, pieceRow, pieceCol);
    }

    /** --- Check movement --- */
    private boolean canMove(int targetRow, int targetCol) {
        for (int[] block : activePiece.getBlocks()) {
            int r = targetRow + block[1];
            int c = targetCol + block[0];
            if (r < 0 || r >= ROWS || c < 0 || c >= COLS || board[r][c] == 1) return false;
        }
        return true;
    }

    private void update() { moveTetrominoDown(); }

    /** --- Pause/Resume --- */
    public void pauseGame(boolean byBack) {
        if (isGameOver || isPaused) return;
        isPaused = true;

        if (timeline != null) timeline.pause();
    }

    public void resumeGame() {
        if (isGameOver || !isPaused) return;
        isPaused = false;
        gameBoard.getControlPanel().clearMessage();
        if (timeline != null) timeline.play();
    }

    public void togglePause() { if (isGameOver) return; if (isPaused) resumeGame(); else pauseGame(false); }

    /** --- Stop game --- */
    public void stop() { if (timeline != null) timeline.stop(); }

    /** --- Reset board --- */
    private void resetBoard() {
        for (int r = 0; r < ROWS; r++) for (int c = 0; c < COLS; c++) board[r][c] = 0;
    }

    /** --- Audio controls --- */
    public void toggleMusic() {
        audio.toggleBackgroundMusic();
        config.setMusicOn(audio.isMusicOn()); // keep config in sync
    }

    public void toggleSound() {
        audio.toggleSound();
        config.setSoundOn(audio.isSoundOn()); // keep config in sync
    }

    public void setMusic(boolean on) {
        audio.setMusic(on);
        config.setMusicOn(on);
    }

    public void setSound(boolean on) {
        audio.setSound(on);
        config.setSoundOn(on);
    }

    /** --- Status getters --- */
    public boolean isPaused() { return isPaused; }
    public boolean isGameOver() { return isGameOver; }

    /** --- Expose ScoreManager for bindings / dialogs --- */
    public ScoreManager getScoreManager() {
        return scoreManager;
    }

    /** --- Show ScoreDialog if current score is in top 10 --- */
    public void showScoreIfTopTen() {
        int playerIndex = 0; // single-player mode
        int score = scoreManager.getScore(playerIndex);

        if (score > 0 && scoreManager.isTopScore(playerIndex)) {
            String configStr = COLS + "*" + ROWS + "(" + scoreManager.getCurrentLevel(playerIndex) + ") "
                    + config.getPlayerOneType() + " Single";
            ScoreDialog dialog = new ScoreDialog(scoreManager, playerIndex, configStr);
            dialog.showAndWait();
        }
    }

    /** --- Top row reached check --- */
    private boolean isTopReached() {
        for (int c = 0; c < COLS; c++) if (board[0][c] == 1) return true;
        return false;
    }

    /** --- Game over handling --- */
    private void handleGameOver(int playerIndex) {
        stop();
        isGameOver = true;
        if (audio.isSoundOn()) audio.playGameOver();

        int score = scoreManager.getScore(playerIndex);
        if (score > 0) {
            String configStr = COLS + "*" + ROWS + "(" + scoreManager.getCurrentLevel(playerIndex) + ") "
                    + config.getPlayerOneType() + " Single";

            ScoreDialog dialog = new ScoreDialog(scoreManager, playerIndex, configStr);
            dialog.showAndWait();
        }
    }
}
