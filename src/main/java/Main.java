import javafx.application.Application;
import javafx.stage.Stage;
import ui.SceneManager;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        SceneManager.init(primaryStage);  // SceneManager shows splash, then main UI
    }

    public static void main(String[] args) {
        launch(args);
    }
}
