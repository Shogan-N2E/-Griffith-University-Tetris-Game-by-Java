package input;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.event.EventHandler;
import logic.Game;
import logic.Tetromino;
import ui.SceneManager;

/**
 * Handles keyboard input for the Tetris game.
 * Manages game controls, menu navigation, and system functions.
 */
public class InputHandler {
    
    private Game game;
    private boolean isGameActive = false;
    private boolean isPaused = false;
    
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
    
    /**
     * Constructor for InputHandler
     */
    public InputHandler() {
        // Initialize input handling
    }
    
    /**
     * Set the game instance for input handling
     * @param game The game instance to control
     */
    public void setGame(Game game) {
        this.game = game;
    }
    
    /**
     * Set the game active state
     * @param active Whether the game is currently active
     */
    public void setGameActive(boolean active) {
        this.isGameActive = active;
        if (!active) {
            isPaused = false;
        }
    }
    
    /**
     * Handle key press events
     * @param event The key event to handle
     */
    public void handleKeyPress(KeyEvent event) {
        KeyCode keyCode = event.getCode();
        
        if (isGameActive) {
            handleGameInput(keyCode);
        } else {
            handleMenuInput(keyCode);
        }
        
        // Handle global shortcuts regardless of game state
        handleGlobalInput(keyCode);
    }
    
    /**
     * Handle game-specific input
     * @param keyCode The pressed key code
     */
    private void handleGameInput(KeyCode keyCode) {
        if (game == null) return;
        
        switch (keyCode) {
            case LEFT:
                moveTetrominoLeft();
                break;
            case RIGHT:
                moveTetrominoRight();
                break;
            case DOWN:
                moveTetrominoDown();
                break;
            case UP:
                rotateTetromino();
                break;
            case SPACE:
                dropTetromino();
                break;
            case P:
                togglePause();
                break;
            case ESCAPE:
                pauseGame();
                break;
            default:
                // Ignore other keys during gameplay
                break;
        }
    }
    
    /**
     * Handle menu navigation input
     * @param keyCode The pressed key code
     */
    private void handleMenuInput(KeyCode keyCode) {
        switch (keyCode) {
            case UP:
                navigateMenuUp();
                break;
            case DOWN:
                navigateMenuDown();
                break;
            case ENTER:
                selectMenuItem();
                break;
            case ESCAPE:
                goBack();
                break;
            default:
                // Ignore other keys in menu
                break;
        }
    }
    
    /**
     * Handle global shortcuts that work in any state
     * @param keyCode The pressed key code
     */
    private void handleGlobalInput(KeyCode keyCode) {
        switch (keyCode) {
            case PLUS:
            case EQUALS:
                increaseVolume();
                break;
            case MINUS:
                decreaseVolume();
                break;
            case M:
                toggleMute();
                break;
            case F11:
                toggleFullscreen();
                break;
            default:
                // Ignore other global keys
                break;
        }
    }
    
    // Game control methods
    private void moveTetrominoLeft() {
        if (game != null && !isPaused) {
            System.out.println("Moving tetromino left");
            // TODO: Implement actual tetromino movement
        }
    }
    
    private void moveTetrominoRight() {
        if (game != null && !isPaused) {
            System.out.println("Moving tetromino right");
            // TODO: Implement actual tetromino movement
        }
    }
    
    private void moveTetrominoDown() {
        if (game != null && !isPaused) {
            System.out.println("Moving tetromino down");
            // TODO: Implement actual tetromino movement
        }
    }
    
    private void rotateTetromino() {
        if (game != null && !isPaused) {
            System.out.println("Rotating tetromino");
            // TODO: Implement actual tetromino rotation
        }
    }
    
    private void dropTetromino() {
        if (game != null && !isPaused) {
            System.out.println("Dropping tetromino");
            // TODO: Implement instant drop
        }
    }
    
    private void togglePause() {
        if (isGameActive) {
            isPaused = !isPaused;
            System.out.println("Game " + (isPaused ? "paused" : "resumed"));
            // TODO: Implement pause overlay
        }
    }
    
    private void pauseGame() {
        if (isGameActive) {
            isPaused = true;
            System.out.println("Game paused");
            // TODO: Show pause menu
        }
    }
    
    // Menu navigation methods
    private void navigateMenuUp() {
        System.out.println("Navigate menu up");
        // TODO: Implement menu navigation
    }
    
    private void navigateMenuDown() {
        System.out.println("Navigate menu down");
        // TODO: Implement menu navigation
    }
    
    private void selectMenuItem() {
        System.out.println("Select menu item");
        // TODO: Implement menu selection
    }
    
    private void goBack() {
        System.out.println("Go back");
        // TODO: Implement back navigation
    }
    
    // Global control methods
    private void increaseVolume() {
        System.out.println("Increase volume");
        // TODO: Implement volume control
    }
    
    private void decreaseVolume() {
        System.out.println("Decrease volume");
        // TODO: Implement volume control
    }
    
    private void toggleMute() {
        System.out.println("Toggle mute");
        // TODO: Implement mute toggle
    }
    
    private void toggleFullscreen() {
        System.out.println("Toggle fullscreen");
        // TODO: Implement fullscreen toggle
    }
    
    /**
     * Get the current pause state
     * @return true if the game is paused
     */
    public boolean isPaused() {
        return isPaused;
    }
    
    /**
     * Get the current game active state
     * @return true if the game is active
     */
    public boolean isGameActive() {
        return isGameActive;
    }
    
    /**
     * Handle key press event (legacy method for backward compatibility)
     * @param key The key string
     */
    public void handleKeyPress(String key) {
        System.out.println("Key pressed: " + key + " (legacy method)");
        // Convert string to KeyCode if needed
        try {
            KeyCode keyCode = KeyCode.valueOf(key.toUpperCase());
            handleKeyPress(new KeyEvent(null, null, KeyEvent.KEY_PRESSED, key, key, keyCode, false, false, false, false));
        } catch (IllegalArgumentException e) {
            System.out.println("Unknown key: " + key);
        }
    }

    /**
     * Get the key pressed handler for JavaFX scene
     * @return EventHandler for key pressed
     */
    public EventHandler<KeyEvent> getKeyPressedHandler() {
        return this::handleKeyPress;
    }

    /**
     * Get the key released handler for JavaFX scene
     * @return EventHandler for key released
     */
    public EventHandler<KeyEvent> getKeyReleasedHandler() {
        return event -> {
            // Optional: handle key release if needed
        };
    }

}

