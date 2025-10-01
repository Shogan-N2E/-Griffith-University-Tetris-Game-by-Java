package logic;

public class AIPlayerController {

    private final Game game;
    private final int playerIndex;

    private int targetRotation = 0;
    private int targetCol = 0;
    private boolean movePlanned = false;

    public AIPlayerController(Game game, int playerIndex) {
        this.game = game;
        this.playerIndex = playerIndex;
    }

    public void onNewPiece() {
        movePlanned = false;
    }

    // Main AI logic
    public void makeMove() {
        Tetromino piece = game.getActivePiece(playerIndex);
        if (piece == null)
            return;

        if (!movePlanned) {
            Move bestMove = findBestMove(piece, game.getBoard(playerIndex));
            if (bestMove == null)
                return;

            targetRotation = bestMove.rotation;
            targetCol = bestMove.col;
            movePlanned = true;
        }

        // Rotate step by step until complete
        if (targetRotation > 0) {
            game.rotateTetromino(playerIndex);
            targetRotation--;
            return;
        }

        int colDiff = targetCol - game.getPieceCol(playerIndex);
        if (colDiff < 0) {
            game.moveTetrominoLeft(playerIndex);
        } else if (colDiff > 0) {
            game.moveTetrominoRight(playerIndex);
        }
        // reset
        if (game.getPieceRow(playerIndex) == getLockRow(piece)) {
            movePlanned = false;
        }
    }

    // Finds the best move
    private Move findBestMove(Tetromino piece, int[][] board) {
        int cols = game.getBoard(playerIndex)[0].length;
        int bestScore = Integer.MIN_VALUE;
        Move bestMove = null;

        int maxRotations = 4;

        for (int rotation = 0; rotation < maxRotations; rotation++) {
            int[][] blocks = simulateRotation(piece, rotation);

            int minCol = -getLeftMostOffset(blocks);
            int maxCol = cols - getRightMostOffset(blocks);

            for (int col = minCol; col <= maxCol; col++) {
                int row = getDropRow(blocks, col, board);
                int score = evaluateBoard(blocks, row, col, board);

                if (score > bestScore) {
                    bestScore = score;
                    bestMove = new Move(col, rotation);
                }
            }
        }
        return bestMove;
    }

    // Simulates rotation
    private int[][] simulateRotation(Tetromino piece, int times) {
        Tetromino copy = new Tetromino(piece.getType());
        for (int i = 0; i < times; i++)
            copy.rotate();
        return copy.getBlocks();
    }

    private int getDropRow(int[][] blocks, int col, int[][] board) {
        int row = 0;
        while (canPlace(blocks, row + 1, col, board))
            row++;
        return row;
    }

    private boolean canPlace(int[][] blocks, int row, int col, int[][] board) {
        for (int[] block : blocks) {
            int r = row + block[1];
            int c = col + block[0];
            if (r < 0 || r >= board.length || c < 0 || c >= board[0].length || board[r][c] != 0) {
                return false;
            }
        }
        return true;
    }

    private int evaluateBoard(int[][] blocks, int row, int col, int[][] board) {
        int[][] tempBoard = copyBoard(board);

        for (int[] block : blocks) {
            int r = row + block[1];
            int c = col + block[0];
            if (r >= 0 && r < tempBoard.length && c >= 0 && c < tempBoard[0].length)
                tempBoard[r][c] = 1;
        }

        int aggregateHeight = getAggregateHeight(tempBoard);
        int holes = getHoles(tempBoard);
        int bumpiness = getBumpiness(tempBoard);
        int clearedLines = getClearedLines(tempBoard);

        return clearedLines * 1000 - aggregateHeight * 5 - holes * 100 - bumpiness * 5;
    }

    private int[][] copyBoard(int[][] board) {
        int[][] copy = new int[board.length][board[0].length];
        for (int r = 0; r < board.length; r++)
            System.arraycopy(board[r], 0, copy[r], 0, board[0].length);
        return copy;
    }

    private int getAggregateHeight(int[][] board) {
        int sum = 0;
        for (int c = 0; c < board[0].length; c++)
            sum += getColumnHeight(board, c);
        return sum;
    }

    private int getColumnHeight(int[][] board, int col) {
        for (int r = 0; r < board.length; r++) {
            if (board[r][col] != 0)
                return board.length - r;
        }
        return 0;
    }

    private int getHoles(int[][] board) {
        int holes = 0;
        for (int c = 0; c < board[0].length; c++) {
            boolean blockFound = false;
            for (int r = 0; r < board.length; r++) {
                if (board[r][c] != 0)
                    blockFound = true;
                else if (blockFound)
                    holes++;
            }
        }
        return holes;
    }

    private int getBumpiness(int[][] board) {
        int bump = 0;
        for (int c = 0; c < board[0].length - 1; c++)
            bump += Math.abs(getColumnHeight(board, c) - getColumnHeight(board, c + 1));
        return bump;
    }

    private int getClearedLines(int[][] board) {
        int lines = 0;
        for (int r = 0; r < board.length; r++) {
            boolean full = true;
            for (int c = 0; c < board[0].length; c++)
                if (board[r][c] == 0)
                    full = false;
            if (full)
                lines++;
        }
        return lines;
    }

    private int getLeftMostOffset(int[][] blocks) {
        int min = Integer.MAX_VALUE;
        for (int[] block : blocks)
            min = Math.min(min, block[0]);
        return min;
    }

    private int getRightMostOffset(int[][] blocks) {
        int max = Integer.MIN_VALUE;
        for (int[] block : blocks)
            max = Math.max(max, block[0]);
        return max;
    }

    private int getLockRow(Tetromino piece) {
        int[][] board = game.getBoard(playerIndex);
        int row = game.getPieceRow(playerIndex);
        while (canPlace(piece.getBlocks(), row + 1, game.getPieceCol(playerIndex), board)) {
            row++;
        }
        return row;
    }

    private static class Move {
        int col;
        int rotation;

        public Move(int col, int rotation) {
            this.col = col;
            this.rotation = rotation;
        }
    }
}
