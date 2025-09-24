package logic;

import javafx.application.Platform;
import networking.ExternalController;
import networking.NetworkClient;
import networking.OpMove;
import networking.PureGame;

import java.util.concurrent.CompletableFuture;

/**
 * ExternalAIController
 *
 * Extends AIController so it can be used where Game expects an AIController.
 * Requests best move from remote server (via ExternalController.handleInput)
 * and executes it step-by-step (rotations, horizontal moves) similarly to AIController.
 *
 * NOTE: network calls are executed off the JavaFX thread to prevent UI blocking.
 */
public class ExternalAIController extends AIController {

    private final Game gameRef;
    private final NetworkClient client;
    private final ExternalController externalController;

    private OpMove currentMove;
    private boolean movePlanned = false;
    private int rotationsRemaining = 0;
    private int targetCol = 0;

    /**
     * Create an ExternalAIController.
     *
     * @param game the Game instance (same as AIController's constructor)
     * @param host server host (e.g., "localhost")
     * @param port server port (e.g., 3000)
     */
    public ExternalAIController(Game game, String host, int port) {
        super(game);                   // call AIController constructor
        this.gameRef = game;           // store reference to the game
        this.client = new NetworkClient(host, port);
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
        Tetromino piece = gameRef.getActivePiece();
        if (piece == null) return;

        // 1) Request a move from the server if not planned yet
        if (!movePlanned) {
            PureGame state = buildPureGame(gameRef);
            CompletableFuture.runAsync(() -> {
                OpMove op = externalController.handleInput(state);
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

        // 2) Execute rotation step-by-step
        if (rotationsRemaining > 0) {
            gameRef.rotateTetromino();
            rotationsRemaining--;
            return;
        }

        // 3) Move horizontally toward target column, one step per tick
        int colDiff = targetCol - gameRef.getPieceCol();
        if (colDiff < 0) {
            gameRef.moveTetrominoLeft();
        } else if (colDiff > 0) {
            gameRef.moveTetrominoRight();
        }

        // 4) If piece is at lock row, reset plan so next piece triggers new request
        if (gameRef.getPieceRow() == getLockRow(piece)) {
            movePlanned = false;
        }
    }

    /**
     * Build PureGame DTO from current Game state for sending to server
     */
    private PureGame buildPureGame(Game g) {
        int[][] cells = g.getBoard();                       // board: 0/1
        int width = g.getCOLS();
        int height = (cells != null ? cells.length : 0);

        String currentShape = "";
        if (g.getActivePiece() != null && g.getActivePiece().getType() != null) {
            currentShape = g.getActivePiece().getType().toString();
        }

        // Game doesn't expose nextPiece, so we send empty string for nextShape
        String nextShape = "";

        return new PureGame(width, height, cells, currentShape, nextShape);
    }

    /**
     * Compute the lock row (final row) for the active piece
     */
    private int getLockRow(Tetromino piece) {
        int[][] board = gameRef.getBoard();
        int row = gameRef.getPieceRow();
        while (canPlace(piece.getBlocks(), row + 1, gameRef.getPieceCol(), board)) {
            row++;
        }
        return row;
    }

    /**
     * Same placement check used by AIController
     */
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
