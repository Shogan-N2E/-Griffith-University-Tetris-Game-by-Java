package ui;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Pane;

public class HighScoreScreen {
    private VBox root;

    public HighScoreScreen(Runnable onBack) {
        Label title = new Label("High Scores (dummy data)");
        VBox scores = new VBox(5);

        // Add 10 dummy scores
        for (int i = 1; i <= 10; i++) {
            Label scoreLabel = new Label(i + ". Player" + i + " - " + (1000 - i * 50));
            scores.getChildren().add(scoreLabel);
        }

        Button backBtn = new Button("Back");
        backBtn.setOnAction(e -> onBack.run());

        root = new VBox(15, title, scores, backBtn);
        root.setStyle("-fx-alignment: center; -fx-padding: 50;");
    }

    public Pane getRoot() {
        return root;
    }
}

