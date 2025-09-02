package ui;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Pane;
import javafx.geometry.Pos;
import logic.Score;
import util.ScoreComparator;
import java.util.List;
import java.util.ArrayList;

/**
 * Placeholder HighScoreScreen.
 * TODO: Replace sample data with real Score objects from ScoreDisplay/Score.json
 * TODO: Sort scores using ScoreComparator
 */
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

        // Placeholder scores
        List<Score> topScores = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            topScores.add(new Score("Player" + (i + 1), 1000 - (i * 100), 1)); // TODO: replace 1 with real level
        }
        // TODO: load real scores from ScoreDisplay/Score.json
        // TODO: sort using ScoreComparator
        topScores.sort(new ScoreComparator());

        // Scores container
        VBox scores = new VBox(5);
        scores.setAlignment(Pos.CENTER);

        // Add rows with alternating colors
        for (int i = 0; i < topScores.size(); i++) {
            Score s = topScores.get(i);
            HBox row = new HBox();
            row.setSpacing(10);
            row.setAlignment(Pos.CENTER);
            row.getStyleClass().add(i % 2 == 0 ? "row-blue" : "row-green");

            Label playerLabel = new Label(s.getName());
            playerLabel.getStyleClass().add("high-score-label");
            playerLabel.setPrefWidth(120);

            Label scoreLabel = new Label(String.valueOf(s.getScore()));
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
