package ui;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.net.URL;

public class SplashScreen {

    private final Scene scene;

    /**
     * Constructor accepts a Stage and a callback Runnable to be executed after splash completes.
     */
    public SplashScreen(Stage stage, Runnable onFinished) {
        URL imageUrl = getClass().getResource("/assets/images/splash.png");
        if (imageUrl == null) {
            throw new RuntimeException("Splash image not found at /assets/images/splash.png");
        }

        // Load splash image
        ImageView logo = new ImageView(new Image(imageUrl.toExternalForm()));
        logo.setPreserveRatio(true);

        // Root container
        StackPane root = new StackPane(logo);
        root.setStyle("-fx-background-color: black;");

        // Create scene and set initial size
        scene = new Scene(root, 393, 852);

        // Bind image size to scene size for dynamic scaling
        logo.fitWidthProperty().bind(scene.widthProperty());
        logo.fitHeightProperty().bind(scene.heightProperty());

        // Fade in animation
        FadeTransition fadeIn = new FadeTransition(Duration.seconds(1.5), logo);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);

        // Fade out animation
        FadeTransition fadeOut = new FadeTransition(Duration.seconds(1.0), logo);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        // After fade in, wait, then fade out
        fadeIn.setOnFinished(e -> {
            PauseTransition wait = new PauseTransition(Duration.seconds(3.5));
            wait.setOnFinished(ev -> fadeOut.play());
            wait.play();
        });

        // After fade out, show start screen
        fadeOut.setOnFinished(e -> onFinished.run());

        // Start animations
        fadeIn.play();
    }

    public Scene getScene() {
        return scene;
    }
}
