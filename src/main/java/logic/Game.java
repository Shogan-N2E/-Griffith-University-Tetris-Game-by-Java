package logic;

/**
 * Sample Game class to demonstrate integration with ScoreManager.
 * This is just a lightweight example for reference.
 */
public class Game {
    private final ScoreManager scoreManager;

    // Sample game board size
    private static final int ROWS = 20;
    private static final int COLS = 10;

    private final int[][] board;

    public Game() {
        scoreManager = new ScoreManager();
        board = new int[ROWS][COLS];
        resetBoard();
    }

    public void start() {
        scoreManager.reset();
        resetBoard();
        System.out.println("Game started");
    }

    /**
     * Simulate placing a tetromino and clearing lines.
     * @param linesCleared number of lines cleared by the last move
     */
    public void placeTetromino(int linesCleared) {
        // Update score based on lines cleared
        scoreManager.addClearedLines(linesCleared);

        System.out.println("Tetromino placed");
        System.out.println("Lines cleared: " + linesCleared);
        System.out.println("Current score: " + scoreManager.getScore());
        System.out.println("Current level: " + scoreManager.getLevel());
    }

    private void resetBoard() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                board[r][c] = 0;
            }
        }
    }

    // Other game logic (collision, movement, etc.) to be implemented elsewhere
}
