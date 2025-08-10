package ui;

import input.InputHandler;
import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Screen;
import javafx.stage.Stage;
import logic.Game;

/**
 * Manages scene transitions for the Tetris application.
 * Handles navigation between Splash, Main, Play, Config, and High Score screens.
 * Window scales dynamically and keeps aspect ratio locked.
 */
public class SceneManager {

    private static Stage primaryStage;

    // Shared InputHandler instance
    private static final InputHandler inputHandler = new InputHandler();

    public static InputHandler getInputHandler() {
        return inputHandler;
    }

    // Original design resolution of the game UI
    private static final double DESIGN_WIDTH = 393;
    private static final double DESIGN_HEIGHT = 852;
    private static final double ASPECT_RATIO = DESIGN_WIDTH / DESIGN_HEIGHT;

    // Flag to prevent splash screen showing multiple times
    private static boolean splashShown = false;

    /**
     * Initialize SceneManager and show splash screen or main screen.
     */
    public static void init(Stage stage) {
        primaryStage = stage;
        primaryStage.setResizable(true);
        primaryStage.setTitle("Tetris Game");

        if (!splashShown) {
            splashShown = true;
            showSplashScreen();
        } else {
            showMainScreen();
        }

        primaryStage.show();

        lockAspectRatio(primaryStage);
    }

    /**
     * Shows the splash screen.
     */
    public static void showSplashScreen() {
        SplashScreen splash = new SplashScreen(primaryStage, SceneManager::showMainScreen);
        primaryStage.setScene(splash.getScene());
        fitStageToDesign(primaryStage);
    }

    /**
     * Shows the main menu screen.
     */
    public static void showMainScreen() {
        MainScreen start = new MainScreen(
                SceneManager::showPlayScreen,
                SceneManager::showConfigurationScreen,
                SceneManager::showHighScoreScreen,
                Platform::exit
        );
        Scene scene = new Scene(start.getRoot());
        bindSceneToStage(scene, start.getRoot());
        applyStyles(scene);
        addInputHandlers(scene);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Tetris - Main Menu");
        fitStageToDesign(primaryStage);

        inputHandler.setGame(null);
        inputHandler.setGameActive(false);
    }

    /**
     * Shows the game play screen.
     */
    public static void showPlayScreen() {
        Game game = new Game();
        inputHandler.setGame(game);
        inputHandler.setGameActive(true);

        GameBoard play = new GameBoard();
        Scene scene = new Scene(play.getRoot());
        bindSceneToStage(scene, play.getRoot());
        applyStyles(scene);
        addInputHandlers(scene);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Tetris - Play");
        fitStageToDesign(primaryStage);
    }

    /**
     * Shows the configuration screen.
     */
    public static void showConfigurationScreen() {
        ConfigurationScreen config = new ConfigurationScreen(SceneManager::showMainScreen);
        Scene scene = new Scene(config.getRoot());
        bindSceneToStage(scene, config.getRoot());
        applyStyles(scene);
        addInputHandlers(scene);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Tetris - Configuration");
        fitStageToDesign(primaryStage);

        inputHandler.setGame(null);
        inputHandler.setGameActive(false);
    }

    /**
     * Shows the high score screen.
     */
    public static void showHighScoreScreen() {
        HighScoreScreen highScore = new HighScoreScreen(SceneManager::showMainScreen);
        Scene scene = new Scene(highScore.getRoot());
        bindSceneToStage(scene, highScore.getRoot());
        applyStyles(scene);
        addInputHandlers(scene);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Tetris - High Scores");
        fitStageToDesign(primaryStage);

        inputHandler.setGame(null);
        inputHandler.setGameActive(false);
    }

    // Add key input handlers to scene
    private static void addInputHandlers(Scene scene) {
        scene.setOnKeyPressed(inputHandler.getKeyPressedHandler());
        scene.setOnKeyReleased(inputHandler.getKeyReleasedHandler());
    }

    // Bind root pane size to stage size so UI resizes dynamically
    private static void bindSceneToStage(Scene scene, Pane root) {
        root.prefWidthProperty().bind(primaryStage.widthProperty());
        root.prefHeightProperty().bind(primaryStage.heightProperty());
    }

    // Apply external CSS styles if available
    private static void applyStyles(Scene scene) {
        var cssUrl = SceneManager.class.getResource("/assets/css/style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
    }

    /**
     * Scales and fits the stage size to design resolution, max 90% of screen size, maintaining aspect ratio.
     */
    private static void fitStageToDesign(Stage stage) {
        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();

        double maxWidth = screenBounds.getWidth() * 0.9;
        double maxHeight = screenBounds.getHeight() * 0.9;

        double scaleWidth = maxWidth / DESIGN_WIDTH;
        double scaleHeight = maxHeight / DESIGN_HEIGHT;

        double scale = Math.min(scaleWidth, scaleHeight);
        scale = Math.min(scale, 1.0); // Don't upscale beyond design size

        stage.setWidth(DESIGN_WIDTH * scale);
        stage.setHeight(DESIGN_HEIGHT * scale);
    }

    /**
     * Locks the window aspect ratio on resize to the original design ratio.
     */
    private static void lockAspectRatio(Stage stage) {
        stage.widthProperty().addListener((obs, oldWidth, newWidth) -> {
            double newHeight = newWidth.doubleValue() / ASPECT_RATIO;
            if (Math.abs(stage.getHeight() - newHeight) > 1) {
                stage.setHeight(newHeight);
            }
        });

        stage.heightProperty().addListener((obs, oldHeight, newHeight) -> {
            double newWidth = newHeight.doubleValue() * ASPECT_RATIO;
            if (Math.abs(stage.getWidth() - newWidth) > 1) {
                stage.setWidth(newWidth);
            }
        });
    }
}
