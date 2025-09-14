package input;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.event.EventHandler;
import logic.Game;
import ui.GameBoard;

/**
 * Handles keyboard input for the Tetris game.
 */
public class InputHandler {

    private Game game;

    public Game getGame() { return game; }

    private GameBoard gameBoard;
    private boolean isGameActive = false;

    public static final KeyCode MOVE_LEFT = KeyCode.LEFT;
    public static final KeyCode MOVE_RIGHT = KeyCode.RIGHT;
    public static final KeyCode MOVE_DOWN = KeyCode.DOWN;
    public static final KeyCode ROTATE = KeyCode.UP;
    public static final KeyCode DROP = KeyCode.SPACE;
    public static final KeyCode PAUSE = KeyCode.P;
    public static final KeyCode ESCAPE = KeyCode.ESCAPE;

    public InputHandler() { }

    public void setGame(Game game) {
        this.game = game;
    }

    public void setGameBoard(GameBoard gameBoard) {
        this.gameBoard = gameBoard;
    }

    public void setGameActive(boolean active) {
        this.isGameActive = active;
    }

    public void handleKeyPress(KeyEvent event) {
        KeyCode keyCode = event.getCode();
        System.out.println("Pressed: " + keyCode + ", isGameActive=" + isGameActive);
        if (!isGameActive || game == null) return;

        switch (keyCode) {
            case LEFT -> game.moveTetrominoLeft();
            case RIGHT -> game.moveTetrominoRight();
            case DOWN -> game.moveTetrominoDown();
            case UP -> game.rotateTetromino();
            case SPACE -> System.out.println("Drop tetromino pressed"); // optional
            case P -> {
                if (game.isPaused()) game.resumeGame();
                else game.pauseGame(false); // false = paused by P key
            }
            case ESCAPE -> {
                // Ignore ESC here; Back button handles exit dialog
            }
            default -> { }
        }
    }

    public EventHandler<KeyEvent> getKeyPressedHandler() {
        return this::handleKeyPress;
    }

    public EventHandler<KeyEvent> getKeyReleasedHandler() {
        return event -> { };
    }

    public boolean isGameActive() {
        return isGameActive;
    }
}
