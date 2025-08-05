
package ui;

/* a sample to get the game start */

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Pane;

public class SplashScreen {
    private final VBox root;

    public SplashScreen(Runnable onContinue) {
        Label label = new Label("Welcome to Tetris!");
        Button continueBtn = new Button("Continue");
        continueBtn.setOnAction(e -> onContinue.run());

        root = new VBox(20, label, continueBtn);
        root.setStyle("-fx-alignment: center; -fx-padding: 50;");
    }

    public Pane getRoot() {
        return root;
    }
}
