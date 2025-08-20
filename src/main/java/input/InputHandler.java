package input;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.event.EventHandler;
import logic.Game;
import ui.GameBoard;
import ui.SceneManager;

/**
 * Handles keyboard input for the Tetris game.
 * Manages game controls, menu navigation, and system functions.
 */
public class InputHandler {

    private Game game;
    private GameBoard gameBoard;
    private boolean isGameActive = false;

    // Game control constants
    public static final KeyCode MOVE_LEFT = KeyCode.LEFT;
    public static final KeyCode MOVE_RIGHT = KeyCode.RIGHT;
    public static final KeyCode MOVE_DOWN = KeyCode.DOWN;
    public static final KeyCode ROTATE = KeyCode.UP;
    public static final KeyCode DROP = KeyCode.SPACE;
    public static final KeyCode PAUSE = KeyCode.P;
    public static final KeyCode ESCAPE = KeyCode.ESCAPE;

    // Menu navigation constants
    public static final KeyCode MENU_UP = KeyCode.UP;
    public static final KeyCode MENU_DOWN = KeyCode.DOWN;
    public static final KeyCode MENU_SELECT = KeyCode.ENTER;
    public static final KeyCode MENU_BACK = KeyCode.ESCAPE;

    // Volume control constants
    public static final KeyCode VOLUME_UP = KeyCode.PLUS;
    public static final KeyCode VOLUME_DOWN = KeyCode.MINUS;
    public static final KeyCode MUTE = KeyCode.M;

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

        // Block game input if Back paused
        if (gameBoard != null && gameBoard.getPauseOverlay() != null && gameBoard.getPauseOverlay().isVisible()
                && gameBoard.getPauseOverlay().isBackPaused()) {
            return; // ignore all game keys
        }

        if (isGameActive) {
            handleGameInput(keyCode);
        } else {
            handleMenuInput(keyCode);
        }

        handleGlobalInput(keyCode);
    }

    private void handleGameInput(KeyCode keyCode) {
        if (game == null) return;

        switch (keyCode) {
            case LEFT -> game.moveTetrominoLeft();
            case RIGHT -> game.moveTetrominoRight();
            case DOWN -> game.moveTetrominoDown();
            case UP -> game.rotateTetromino();
            case SPACE -> System.out.println("Drop tetromino pressed"); // optional
            case P -> game.togglePause(); // toggle pause overlay
            case ESCAPE -> game.pause();   // pause game
            default -> { }
        }
    }

    private void handleMenuInput(KeyCode keyCode) {
        switch (keyCode) {
            case UP -> System.out.println("Navigate menu up");
            case DOWN -> System.out.println("Navigate menu down");
            case ENTER -> System.out.println("Select menu item");
            case ESCAPE -> System.out.println("Go back");
            default -> { }
        }
    }

    private void handleGlobalInput(KeyCode keyCode) {
        switch (keyCode) {
            case PLUS, EQUALS -> System.out.println("Increase volume");
            case MINUS -> System.out.println("Decrease volume");
            case M -> System.out.println("Toggle mute");
            case F11 -> System.out.println("Toggle fullscreen");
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
