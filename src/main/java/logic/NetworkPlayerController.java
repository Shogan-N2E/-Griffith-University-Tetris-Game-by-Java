package logic;

import javafx.application.Platform;
import java.util.concurrent.*;
import networking.ExternalController;
import networking.OpMove;
import networking.PureGame;

/**
 * NetworkPlayerController
 *
 * Extends AIPlayerController but fetches moves from a remote server
 * and executes them step-by-step.
 */
public class NetworkPlayerController extends AIPlayerController {

    private final Game gameRef;
    private final int playerIndex;
    private final ExternalController externalController;

    private OpMove currentMove;
    private boolean movePlanned = false;
    private int rotationsRemaining = 0;
    private int targetCol = 0;

    public NetworkPlayerController(Game game, int playerIndex, String host, int port) {
        super(game, playerIndex);        // Pass playerIndex to AIPlayerController
        this.gameRef = game;
        this.playerIndex = playerIndex;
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
        if (gameRef.getActivePiece(playerIndex) == null) return;

        // 1) Request a move if not yet planned
        if (!movePlanned) {
            PureGame state = buildPureGame(gameRef);
            CompletableFuture
                    .supplyAsync(() -> {
                        try {
                            return externalController.handleInput(state);
                        } catch (Exception e) {
                            System.err.println("[NetworkPlayerController] Failed to get move: " + e.getMessage());
                            return null;
                        }
                    })
                    .orTimeout(2, TimeUnit.SECONDS)
                    .exceptionally(ex -> {
                        System.err.println("[NetworkPlayerController] Timeout or error: " + ex.getMessage());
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
            gameRef.rotateTetromino(playerIndex);
            rotationsRemaining--;
            return;
        }

        // 3) Execute horizontal movement (one per tick)
        int colDiff = targetCol - gameRef.getPieceCol(playerIndex);
        if (colDiff < 0) {
            gameRef.moveTetrominoLeft(playerIndex);
        } else if (colDiff > 0) {
            gameRef.moveTetrominoRight(playerIndex);
        }

        // 4) Reset plan if piece has reached its lock row
        if (gameRef.getPieceRow(playerIndex) >= getLockRow(gameRef.getActivePiece(playerIndex))) {
            movePlanned = false;
        }
    }

    /** Build a simplified game state for the server */
    private PureGame buildPureGame(Game g) {
        int[][] board = g.getBoard(playerIndex);
        int[][] currentShape = g.getActivePiece(playerIndex) != null ? g.getActivePiece(playerIndex).getBlocks() : null;
        int[][] nextShape = g.getNextPiece(playerIndex) != null ? g.getNextPiece(playerIndex).getBlocks() : null;

        return new PureGame(board[0].length, board.length, board, currentShape, nextShape);
    }

    /** Calculate the row where the current piece would lock */
    private int getLockRow(Tetromino piece) {
        int[][] board = gameRef.getBoard(playerIndex);
        int row = gameRef.getPieceRow(playerIndex);
        while (canPlace(piece.getBlocks(), row + 1, gameRef.getPieceCol(playerIndex), board)) {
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
