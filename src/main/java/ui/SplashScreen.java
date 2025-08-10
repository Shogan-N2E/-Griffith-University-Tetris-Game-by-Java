package ui;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;
import java.net.URL;

public class SplashScreen {

    private final Scene scene;

    /**
     * Constructor accepts a callback Runnable to be executed after splash completes.
     */
    public SplashScreen(Runnable onFinished) {
        URL imageUrl = getClass().getResource("/assets/images/splash.png");
        if (imageUrl == null) {
            throw new RuntimeException("Splash image not found at /assets/images/splash.png");
        }
        //Load splash image from resources folder
        ImageView logo = new ImageView(new Image(imageUrl.toExternalForm()));
        logo.setPreserveRatio(true);
        logo.setFitWidth(393); // match splash width

        // Root container
        StackPane root = new StackPane(logo);
        root.setStyle("-fx-background-color: black;");

        // Create scene with exact size
        scene = new Scene(root, 393, 852);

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
            //wait 3.5 seconds before fade out
            PauseTransition wait = new PauseTransition(Duration.seconds(3.5));
            wait.setOnFinished(ev -> fadeOut.play());
            wait.play();
        });

        // After fade out, show start screen
        fadeOut.setOnFinished(e -> onFinished.run());

        // Start animations automatically
        fadeIn.play();
    }

    public Scene getScene() {
        return scene;
    }
}




