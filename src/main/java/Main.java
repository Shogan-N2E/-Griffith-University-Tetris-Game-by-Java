import javafx.application.Application;
import javafx.stage.Stage;
import ui.SceneManager;
import ui.ConfigurationScreen;
import javafx.scene.Scene;

public class Main extends Application {

    private SceneManager sceneManager;  // store the SceneManager instance

    @Override
    public void start(Stage primaryStage) {
        // Create SceneManager instance with primary stage and number of players
        sceneManager = new SceneManager(primaryStage, 2);

        // Initialize SceneManager (shows splash screen or main menu)
        sceneManager.init();

        // Example: opening ConfigurationScreen using instance-based SceneManager
        ConfigurationScreen configScreen = new ConfigurationScreen(sceneManager);

        // You can show ConfigurationScreen like this if needed:
        // Scene configScene = new Scene(configScreen.getRoot());
        // primaryStage.setScene(configScene);
        // primaryStage.setTitle("Tetris - Configuration");
        // primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
