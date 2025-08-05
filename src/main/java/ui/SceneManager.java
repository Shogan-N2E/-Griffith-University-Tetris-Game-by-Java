
package ui;

import javafx.scene.Scene;
import javafx.stage.Stage;

public class SceneManager {
    public static void showSplashScreen(Stage stage) {
        // Temporary dummy scene
        Scene scene = new Scene(new javafx.scene.control.Label("Tetris Splash Screen"), 400, 600);
        stage.setScene(scene);
        stage.setTitle("Tetris");
        stage.show();
    }
}
