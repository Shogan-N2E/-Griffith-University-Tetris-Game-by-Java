package logic;

import javafx.application.Platform;
import java.util.concurrent.*;
import networking.ExternalController;
import networking.OpMove;
import networking.PureGame;

import java.util.concurrent.CompletableFuture;

/**
 * ExternalAIController
 *
 * Requests the best move from a remote server and executes it step-by-step.
 */
public class ExternalAIController extends AIController {

    private final Game gameRef;
    private final ExternalController externalController;

    private OpMove currentMove;
    private boolean movePlanned = false;
    private int rotationsRemaining = 0;
    private int targetCol = 0;

    public ExternalAIController(Game game, String host, int port) {
        super(game);
        this.gameRef = game;
        this.externalController = new ExternalController(game, host, port);
    }

    @Override
    public void onNewPiece() {
        movePlanned = false;
        currentMove = null;
        rotationsRemaining = 0;
        targetCol = 0;
    }

    @Override
    public void makeMove() {
        if (gameRef.getActivePiece() == null) return;

        // 1) Request a move if not yet planned
        if (!movePlanned) {
            PureGame state = buildPureGame(gameRef);
            CompletableFuture
                    .supplyAsync(() -> {
                        try {
                            // Add timeout in case server hangs
                            return externalController.handleInput(state);
                        } catch (Exception e) {
                            System.err.println("[ExternalAIController] Failed to get move: " + e.getMessage());
                            return null;
                        }
                    })
                    .orTimeout(2, TimeUnit.SECONDS)  // 🔒 prevent grey freeze
                    .exceptionally(ex -> {
                        System.err.println("[ExternalAIController] Timeout or error: " + ex.getMessage());
                        return null;
                    })
                    .thenAccept(op -> {
                        if (op != null) {
                            Platform.runLater(() -> {
                                currentMove = op;
                                rotationsRemaining = op.getOpRotate();
                                targetCol = op.getOpX();
                                movePlanned = true;
                            });
                        }
                    });
            return; // wait for async result
        }

        // 2) Execute rotation step (one per tick)
        if (rotationsRemaining > 0) {
            gameRef.rotateTetromino();
            rotationsRemaining--;
            return;
        }

        // 3) Execute horizontal movement (one per tick)
        int colDiff = targetCol - gameRef.getPieceCol();
        if (colDiff < 0) {
            gameRef.moveTetrominoLeft();
        } else if (colDiff > 0) {
            gameRef.moveTetrominoRight();
        }

        // 4) Reset plan if piece has reached its lock row
        if (gameRef.getPieceRow() >= getLockRow(gameRef.getActivePiece())) {
            movePlanned = false;
        }
    }

    /** Build a simplified game state for the server */
    private PureGame buildPureGame(Game g) {
        int[][] board = g.getBoard();
        int[][] currentShape = g.getActivePiece() != null ? g.getActivePiece().getBlocks() : null;
        int[][] nextShape = g.getNextPiece() != null ? g.getNextPiece().getBlocks() : null;

        return new PureGame(g.getCOLS(), board.length, board, currentShape, nextShape);
    }

    /** Calculate the row where the current piece would lock */
    private int getLockRow(Tetromino piece) {
        int[][] board = gameRef.getBoard();
        int row = gameRef.getPieceRow();
        while (canPlace(piece.getBlocks(), row + 1, gameRef.getPieceCol(), board)) {
            row++;
        }
        return row;
    }

    /** Check if the piece can be placed at the target location */
    private boolean canPlace(int[][] blocks, int row, int col, int[][] board) {
        if (blocks == null || board == null) return false;
        for (int[] block : blocks) {
            int r = row + block[1];
            int c = col + block[0];
            if (r < 0 || r >= board.length || c < 0 || c >= board[0].length || board[r][c] != 0) {
                return false;
            }
        }
        return true;
    }
}
