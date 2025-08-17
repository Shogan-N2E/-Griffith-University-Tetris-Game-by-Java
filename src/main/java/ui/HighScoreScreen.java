package ui;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Pane;

public class HighScoreScreen {
    private VBox root;

    public HighScoreScreen(Runnable onBack) {
        // Title
        Label title = new Label("High Scores");
        title.getStyleClass().add("title-text");

        // Header: Player      Score
        HBox header = new HBox();
        header.setSpacing(100); // space between player and score
        header.setStyle("-fx-alignment: center;");
        Label playerLabel = new Label("Player");
        playerLabel.getStyleClass().add("header-label");
        Label scoreLabel = new Label("Score");
        scoreLabel.getStyleClass().add("header-label");
        header.getChildren().addAll(playerLabel, scoreLabel);

        // Dummy data
        VBox scores = new VBox(5);
        scores.setStyle("-fx-alignment: center;");

        for (int i = 1; i <= 10; i++) {
            HBox row = new HBox();
            row.setSpacing(100);
            row.setStyle("-fx-alignment: center;");
            Label p = new Label("Player" + i);
            p.getStyleClass().add("high-score-label");
            Label s = new Label(String.valueOf(1000 - i * 50));
            s.getStyleClass().add("high-score-label");
            row.getChildren().addAll(p, s);
            scores.getChildren().add(row);
        }

        // Back button
        Button backBtn = new Button("Back");
        backBtn.getStyleClass().add("back-button");
        backBtn.setOnAction(e -> onBack.run());

        root = new VBox(15, title, header, scores, backBtn);
        root.setStyle("-fx-alignment: center; -fx-padding: 50;");
    }

    public Pane getRoot() {
        return root;
    }
}
