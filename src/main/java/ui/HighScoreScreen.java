package ui;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Pane;
import javafx.geometry.Pos;

// Define a record to hold player + score
record HighScore(String player, int score) {}

public class HighScoreScreen extends ScreenBase {
    private VBox root;

    public HighScoreScreen(Runnable onBack) {
        // Title
        Label title = new Label("High Scores");
        title.getStyleClass().add("title-text");

        // Header
        HBox header = new HBox();
        header.setSpacing(30);

        header.setAlignment(Pos.CENTER);
        Label playerHeader = new Label("Player");
        playerHeader.getStyleClass().add("header-label");
        playerHeader.setPrefWidth(120);

        Label scoreHeader = new Label("Score");
        scoreHeader.getStyleClass().add("header-label");
        scoreHeader.setPrefWidth(120);
        scoreHeader.setAlignment(Pos.CENTER);

        header.getChildren().addAll(playerHeader, scoreHeader);

        // High score data using record
        HighScore[] highScores = new HighScore[10];
        for (int i = 0; i < highScores.length; i++) {
            highScores[i] = new HighScore("Player" + (i + 1), 1000 - (i * 100));
        }

        // Scores container
        VBox scores = new VBox(5);
        scores.setAlignment(Pos.CENTER);

        // Add rows with alternating colors
        for (int i = 0; i < highScores.length; i++) {
            HighScore hs = highScores[i]; // assume HighScore is a record
            HBox row = new HBox();
            row.setSpacing(10);
            row.setAlignment(Pos.CENTER);

            // Alternate row colors
            row.getStyleClass().add(i % 2 == 0 ? "row-blue" : "row-green");

            Label playerLabel = new Label(hs.player());
            playerLabel.getStyleClass().add("high-score-label");
            playerLabel.setPrefWidth(120);

            Label scoreLabel = new Label(String.valueOf(hs.score()));
            scoreLabel.getStyleClass().add("high-score-label");
            scoreLabel.setPrefWidth(120);
            scoreLabel.setAlignment(Pos.CENTER);

            row.getChildren().addAll(playerLabel, scoreLabel);
            scores.getChildren().add(row);
        }

        // Back button
        Button backBtn = new Button("Back");
        backBtn.getStyleClass().add("back-button");
        backBtn.setOnAction(e -> onBack.run());

        root = new VBox(15, title, header, scores, backBtn);
        root.setStyle("-fx-alignment: center; -fx-padding: 100;");
    }

    @Override
    public Pane getRoot() {
        return root;
    }
}