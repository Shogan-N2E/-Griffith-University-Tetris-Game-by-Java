package logic;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import ui.GameBoard;

public class Game {
    private final ScoreManager scoreManager;
    private static final int ROWS = 20;
    private static final int COLS = 10;
    private final int[][] board;
    private Timeline timeline;
    private final GameBoard gameBoard;

    private Tetromino activePiece;
    private int pieceRow;
    private int pieceCol;
    private boolean isPaused = false;
    private boolean isGameOver = false;

    public Game(GameBoard gameBoard) {
        this.gameBoard = gameBoard;
        this.gameBoard.setGame(this); // link back to Game
        scoreManager = new ScoreManager();
        board = new int[ROWS][COLS];
        resetBoard();
    }

    public void start() {
        isGameOver = false;
        scoreManager.reset();
        resetBoard();
        spawnPiece();
        timeline = new Timeline(new KeyFrame(Duration.millis(500), e -> { if (!isPaused) update(); }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void spawnPiece() {
        activePiece = new Tetromino(Tetromino.Type.values()[(int) (Math.random() * 7)]);
        pieceRow = 0;
        pieceCol = COLS / 2 - 1;
        if (!canMove(pieceRow, pieceCol)) {
            stop();
            gameBoard.getControlPanel().showMessage("Game Over!");
            isGameOver = true;
        }
    }

    private void lockPiece() {
        if (activePiece == null) return;

        for (int[] block : activePiece.getBlocks()) {
            int r = pieceRow + block[1];
            int c = pieceCol + block[0];
            if (r >= 0 && r < ROWS && c >= 0 && c < COLS) board[r][c] = 1;
        }

        boolean[][] boardCopy = new boolean[ROWS][COLS];
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                boardCopy[r][c] = board[r][c] == 1;

        gameBoard.mergeTetromino(activePiece, pieceRow, pieceCol);
        clearFullLines();

        if (isTopReached()) {
            stop();
            gameBoard.getControlPanel().showMessage("Game Over!");
            activePiece = null;
            isGameOver = true;
        } else {
            activePiece = null;
            spawnPiece();
        }
    }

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

        if (clearedCount > 0) {
            final int[] rowsCopy = new int[clearedCount];
            System.arraycopy(clearedRows, 0, rowsCopy, 0, clearedCount);
            final int finalClearedCount = clearedCount;

            final boolean[][] boardCopy = new boolean[ROWS][COLS];
            for (int r = 0; r < ROWS; r++)
                for (int c = 0; c < COLS; c++)
                    boardCopy[r][c] = board[r][c] == 1;

            gameBoard.flashClearedLines(rowsCopy, clearedCount, () -> {
                scoreManager.addClearedLines(finalClearedCount);
                gameBoard.setBoard(boardCopy);
            });
        } else {
            final boolean[][] boardCopy = new boolean[ROWS][COLS];
            for (int r = 0; r < ROWS; r++)
                for (int c = 0; c < COLS; c++)
                    boardCopy[r][c] = board[r][c] == 1;
            gameBoard.setBoard(boardCopy);
        }
    }

    private boolean isTopReached() {
        for (int c = 0; c < COLS; c++) if (board[0][c] == 1) return true;
        return false;
    }

    /** GAME CONTROLS */
    public void moveTetrominoLeft() { if (activePiece == null || isPaused) return; if (canMove(pieceRow, pieceCol - 1)) pieceCol--; gameBoard.drawTetromino(activePiece, pieceRow, pieceCol); }
    public void moveTetrominoRight() { if (activePiece == null || isPaused) return; if (canMove(pieceRow, pieceCol + 1)) pieceCol++; gameBoard.drawTetromino(activePiece, pieceRow, pieceCol); }
    public void moveTetrominoDown() { if (activePiece == null || isPaused) return; if (canMove(pieceRow + 1, pieceCol)) pieceRow++; else lockPiece(); gameBoard.drawTetromino(activePiece, pieceRow, pieceCol); }
    public void rotateTetromino() { if (activePiece == null || isPaused) return; int[][] rotated = activePiece.getRotatedBlocks(); boolean canRotate = true; for (int[] block : rotated) { int r = pieceRow + block[1]; int c = pieceCol + block[0]; if (r < 0 || r >= ROWS || c < 0 || c >= COLS || board[r][c] == 1) { canRotate = false; break; } } if (canRotate) activePiece.rotate(); gameBoard.drawTetromino(activePiece, pieceRow, pieceCol); }

    private boolean canMove(int targetRow, int targetCol) { for (int[] block : activePiece.getBlocks()) { int r = targetRow + block[1]; int c = targetCol + block[0]; if (c < 0 || c >= COLS || r < 0 || r >= ROWS) return false; if (board[r][c] == 1) return false; } return true; }

    private void update() { moveTetrominoDown(); }

    /** PAUSE/RESUME FOR BACK BUTTON */
    public void pauseGame(boolean byBack) {
        if (isGameOver) return;
        isPaused = true;
        gameBoard.getControlPanel().showMessage("Game is paused.\nPress \"P\" to continue.");
    }

    public void resumeGame() {
        if (isGameOver) return;
        isPaused = false;
        gameBoard.getControlPanel().clearMessage();
    }

    public void togglePause() {
        if (isGameOver) return;
        if (isPaused) resumeGame(); else pauseGame(false);
    }

    public void stop() { if (timeline != null) timeline.stop(); }

    private void resetBoard() { for (int r = 0; r < ROWS; r++) for (int c = 0; c < COLS; c++) board[r][c] = 0; }

    public boolean isPaused() { return isPaused; }
    public boolean isGameOver() { return isGameOver; }
}