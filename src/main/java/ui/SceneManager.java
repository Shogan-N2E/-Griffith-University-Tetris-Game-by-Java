package ui;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SceneManager {

    private static Stage primaryStage;

    public static void init(Stage stage) {
        primaryStage = stage;
        showSplashScreen();
    }

    public static void showSplashScreen() {
        SplashScreen splash = new SplashScreen(() -> showStartScreen());
        Scene scene = new Scene(splash.getRoot(), 400, 600);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Tetris - Splash");
        primaryStage.show();
    }

    public static void showStartScreen() {
        StartScreen start = new StartScreen(
                () -> showPlayScreen(),
                () -> showConfigurationScreen(),
                () -> showHighScoreScreen(),
                () -> Platform.exit()
        );
        Scene scene = new Scene(start.getRoot(), 400, 600);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Tetris - Main Menu");
        primaryStage.show();
    }

    public static void showPlayScreen() {
        GameBoard play = new GameBoard();
        Scene scene = new Scene(play.getRoot(), 400, 600);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Tetris - Play");
        primaryStage.show();
    }

    public static void showConfigurationScreen() {
        ConfigurationScreen config = new ConfigurationScreen(() -> showStartScreen());
        Scene scene = new Scene(config.getRoot(), 400, 600);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Tetris - Configuration");
        primaryStage.show();
    }

    public static void showHighScoreScreen() {
        HighScoreScreen highScore = new HighScoreScreen(() -> showStartScreen());
        Scene scene = new Scene(highScore.getRoot(), 400, 600);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Tetris - High Scores");
        primaryStage.show();
    }
}
