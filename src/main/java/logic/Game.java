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

    // Active Tetromino
    private Tetromino activePiece;
    private int pieceRow;
    private int pieceCol;

    public Game(GameBoard gameBoard) {
        this.gameBoard = gameBoard;
        scoreManager = new ScoreManager();
        board = new int[ROWS][COLS];
        resetBoard();
    }

    public void start() {
        scoreManager.reset();
        resetBoard();
        spawnPiece();

        // Game loop
        timeline = new Timeline(new KeyFrame(Duration.millis(500), event -> update()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void spawnPiece() {
        activePiece = new Tetromino(Tetromino.Type.values()[(int) (Math.random() * 7)]);
        pieceRow = 0;
        pieceCol = COLS / 2 - 1;
    }

    private void lockPiece() {
        boolean[][] board = gameBoard.getBoard(); // get the locked pieces board

        for (int[] block : activePiece.getBlocks()) {
            int r = pieceRow + block[1];
            int c = pieceCol + block[0];

            if (r >= 0 && r < board.length && c >= 0 && c < board[0].length) {
                board[r][c] = true; // mark the cell as occupied
            }
        }

        System.out.println(activePiece.getType() + " locked at row " + pieceRow + ", col " + pieceCol);
        activePiece = null;
    }

    public void moveCurrentPieceLeft() {
        if (canMove(pieceRow, pieceCol - 1)) {
            pieceCol--;
            gameBoard.redraw(activePiece, pieceRow, pieceCol);
        }
    }

    public void moveCurrentPieceRight() {
        if (canMove(pieceRow, pieceCol + 1)) {
            pieceCol++;
            gameBoard.redraw(activePiece, pieceRow, pieceCol);
        }
    }

    public void rotateCurrentPiece() {
        if (activePiece == null)
            return;

        // Get the rotated shape
        int[][] rotatedBlocks = activePiece.getRotatedBlocks();

        // Check if rotated piece can fit in current position
        boolean canRotate = true;
        for (int[] block : rotatedBlocks) {
            int r = pieceRow + block[1];
            int c = pieceCol + block[0];

            // Check bounds and collision with locked blocks
            if (r < 0 || r >= ROWS || c < 0 || c >= COLS || board[r][c] == 1) {
                canRotate = false;
                break;
            }
        }

        if (canRotate) {
            activePiece.rotate();
        }
    }

    public void moveCurrentPieceDown() {
        if (canMove(pieceRow, pieceCol + 1)) {
            pieceRow++;
            gameBoard.redraw(activePiece, pieceRow, pieceCol);
        }

    }

    private boolean canMove(int targetRow, int targetCol) {
        boolean[][] board = gameBoard.getBoard();
        for (int[] block : activePiece.getBlocks()) {
            int r = targetRow + block[1];
            int c = targetCol + block[0];

            // Check boundaries
            if (c < 0 || c >= COLS || r < 0 || r >= ROWS) {
                return false;
            }

            // Check collision with locked pieces
            if (board[r][c]) {
                return false;
            }
        }
        return true;
    }

    private void update() {
        if (activePiece == null) {
            spawnPiece();
        } else {
            pieceRow++;

            // Check bottom & locked piece collision
            boolean collision = false;
            boolean[][] board = gameBoard.getBoard();

            for (int[] block : activePiece.getBlocks()) {
                int r = pieceRow + block[1];
                int c = pieceCol + block[0];

                if (r >= ROWS || board[r][c]) {
                    collision = true;
                    break;
                }
            }

            if (collision) {
                pieceRow--;
                lockPiece();
                spawnPiece();
            }
        }

        gameBoard.redraw(activePiece, pieceRow, pieceCol);
    }

    public void stop() {
        if (timeline != null) {
            timeline.stop();
        }
    }

    private void resetBoard() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                board[r][c] = 0;
            }
        }
    }
}
