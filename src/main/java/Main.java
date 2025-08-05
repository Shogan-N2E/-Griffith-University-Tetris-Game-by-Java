// No package declaration
import ui.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) {
        SceneManager.showSplashScreen(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
