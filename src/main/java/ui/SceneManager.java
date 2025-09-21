package ui;

import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Screen;
import javafx.stage.Stage;

import javafx.fxml.FXMLLoader;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Region;
import java.io.IOException;

import logic.Game;
import logic.ScoreManager;

/**
 * Manages scene transitions for the Tetris application.
 * Handles navigation between Splash, Main, Play, Config, and High Score screens.
 * Window scales dynamically and keeps aspect ratio locked.
 */
public class SceneManager {

    private static Stage primaryStage;

    // Shared ScoreManager instance for the whole app
    private static final ScoreManager scoreManager = new ScoreManager();

    private static final double DESIGN_WIDTH = 1024;
    private static final double DESIGN_HEIGHT = 900;
    private static final double ASPECT_RATIO = DESIGN_WIDTH / DESIGN_HEIGHT;
    private static boolean splashShown = false;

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

    public static void showSplashScreen() {
        SplashScreen splash = new SplashScreen(primaryStage, SceneManager::showMainScreen);
        primaryStage.setScene(splash.getScene());
        fitStageToDesign(primaryStage);
    }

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
        primaryStage.setScene(scene);
        primaryStage.setTitle("Tetris - Main Menu");
        fitStageToDesign(primaryStage);
    }

    public static void showPlayScreen() {
        GameBoard play = new GameBoard();

        // Get the singleton GameConfig instance
        config.GameConfig gameConfig = config.GameConfig.getInstance();

        // Pass both GameBoard and GameConfig to Game constructor
        Game game = new Game(play, gameConfig);

        // Link key controls
        play.setGameWithControls(game);

        Scene scene = new Scene(play.getRoot());
        bindSceneToStage(scene, play.getRoot());
        applyStyles(scene);

        // Scene-level key handling
        scene.setOnKeyPressed(event -> {
            System.out.println("Scene key pressed: " + event.getCode());
            play.forwardKeyPress(event); // delegate to GameBoard
        });

        primaryStage.setScene(scene);
        primaryStage.setTitle("Tetris - Play");
        fitStageToDesign(primaryStage);

        // Ensure GameBoard can receive key input
        Platform.runLater(() -> {
            play.requestKeyFocus(); // forwards to layer.requestFocus()
        });

        game.start();
    }

    public static void showConfigurationScreen() {
        ConfigurationScreen config = new ConfigurationScreen(SceneManager::showMainScreen);
        Scene scene = new Scene(config.getRoot());
        bindSceneToStage(scene, config.getRoot());
        applyStyles(scene);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Tetris - Configuration");
        fitStageToDesign(primaryStage);
    }

    public static void showHighScoreScreen() {
        HighScoreScreen highScoreScreen = new HighScoreScreen(scoreManager, SceneManager::showMainScreen);
        Scene scene = new Scene(highScoreScreen.getRoot());
        applyStyles(scene);
        bindSceneToStage(scene, highScoreScreen.getRoot());

        primaryStage.setScene(scene);
        primaryStage.setTitle("Tetris - High Scores");
        fitStageToDesign(primaryStage);
    }


    private static void applyStyles(Scene scene) {
        var cssUrl = SceneManager.class.getResource("/assets/css/style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
    }

    private static void bindSceneToStage(Scene scene, Region root) {
        root.prefWidthProperty().bind(primaryStage.widthProperty());
        root.prefHeightProperty().bind(primaryStage.heightProperty());
    }

    private static void fitStageToDesign(Stage stage) {
        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        double maxWidth = screenBounds.getWidth() * 0.9;
        double maxHeight = screenBounds.getHeight() * 0.9;

        double scaleWidth = maxWidth / DESIGN_WIDTH;
        double scaleHeight = maxHeight / DESIGN_HEIGHT;
        double scale = Math.min(scaleWidth, scaleHeight);
        scale = Math.min(scale, 1.0);

        stage.setWidth(DESIGN_WIDTH * scale);
        stage.setHeight(DESIGN_HEIGHT * scale);
    }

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
