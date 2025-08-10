package ui;

import input.InputHandler;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;
import logic.Game;

/**
 * Manages scene transitions for the Tetris application.
 * Handles navigation between Splash, Start, Play, Config, and High Score screens.
 */
public class SceneManager {

    private static Stage primaryStage;

    // Helper method to apply CSS if file exists
    private static void applyStyles(Scene scene) {
        var cssUrl = SceneManager.class.getResource("/assets/css/style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
    }

    // Shared InputHandler instance for use across different screens if needed
    private static final InputHandler inputHandler = new InputHandler();

    public static InputHandler getInputHandler() {
        return inputHandler;
    }

    // Fixed application window size
    private static final int WIDTH = 393;
    private static final int HEIGHT = 852;

    /**
     * Initializes the SceneManager with the primary stage and shows the splash screen.
     */
    public static void init(Stage stage) {
        primaryStage = stage;
        showSplashScreen();
    }

    /**
     * Displays the splash screen.
     */
    public static void showSplashScreen() {
        // Pass a callback to show start screen after splash
        SplashScreen splash = new SplashScreen(SceneManager::showStartScreen);
        primaryStage.setScene(splash.getScene());
        primaryStage.setTitle("Tetris - Splash");
        primaryStage.show();
    }

    /**
     * Displays the main start screen with navigation options.
     */
    public static void showStartScreen() {
        System.out.println("Showing start screen");
        StartScreen start = new StartScreen(
                SceneManager::showPlayScreen,
                SceneManager::showConfigurationScreen,
                SceneManager::showHighScoreScreen,
                Platform::exit
        );
        Scene scene = new Scene(start.getRoot(), WIDTH, HEIGHT);
        applyStyles(scene); //Apply CSS
        addInputHandlers(scene);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Tetris - Main Menu");
        primaryStage.show();

        // When on menus, no active game
        inputHandler.setGame(null);
        inputHandler.setGameActive(false);
    }

    /**
     * Displays the game play screen.
     */
    public static void showPlayScreen() {
        Game game = new Game();              // Create new game instance
        inputHandler.setGame(game);          // Set game to input handler
        inputHandler.setGameActive(true);    // Mark game as active

        GameBoard play = new GameBoard();
        Scene scene = new Scene(play.getRoot(), WIDTH, HEIGHT);
        applyStyles(scene); //Apply CSS
        addInputHandlers(scene);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Tetris - Play");
        primaryStage.show();
    }

    /**
     * Displays the configuration screen.
     */
    public static void showConfigurationScreen() {
        ConfigurationScreen config = new ConfigurationScreen(SceneManager::showStartScreen);
        Scene scene = new Scene(config.getRoot(), WIDTH, HEIGHT);
        applyStyles(scene); //Apply CSS
        addInputHandlers(scene);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Tetris - Configuration");

        // No active game during config
        inputHandler.setGame(null);
        inputHandler.setGameActive(false);

        primaryStage.show();
    }

    /**
     * Displays the high score screen.
     */
    public static void showHighScoreScreen() {
        HighScoreScreen highScore = new HighScoreScreen(SceneManager::showStartScreen);
        Scene scene = new Scene(highScore.getRoot(), WIDTH, HEIGHT);
        applyStyles(scene); //Apply CSS
        addInputHandlers(scene);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Tetris - High Scores");

        // No active game during high score view
        inputHandler.setGame(null);
        inputHandler.setGameActive(false);

        primaryStage.show();
    }

    /**
     * Helper method to add input handlers to a scene.
     */
    private static void addInputHandlers(Scene scene) {
        scene.setOnKeyPressed(inputHandler.getKeyPressedHandler());
        scene.setOnKeyReleased(inputHandler.getKeyReleasedHandler());
    }
}
