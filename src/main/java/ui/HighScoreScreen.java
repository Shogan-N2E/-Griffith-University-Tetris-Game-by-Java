package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import logic.Score;
import logic.ScoreManager;
import util.ScoreComparator;

import java.util.Collections;
import java.util.List;

public class HighScoreScreen extends ScreenBase {

    private VBox root;
    private GridPane scoresGrid;
    private ScoreManager scoreManager;
    private List<Score> topScores;

    public HighScoreScreen(ScoreManager scoreManager, Runnable onBack) {
        this.scoreManager = scoreManager; // use shared instance

        // Title
        Label title = new Label("High Scores");
        title.getStyleClass().add("title-text");
        VBox titleBox = new VBox(title);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.setPadding(new Insets(20, 0, 10, 0));

        // Clear Button
        Button clearBtn = new Button("Clear High Scores");
        clearBtn.getStyleClass().add("clear-btn");
        clearBtn.setOnAction(e -> clearTopScores());

        HBox clearRow = new HBox(clearBtn);
        clearRow.setAlignment(Pos.CENTER_RIGHT);
        clearRow.setPadding(new Insets(0, 40, 10, 40));

        // Grid
        scoresGrid = new GridPane();
        scoresGrid.setHgap(20);
        scoresGrid.setVgap(10);
        scoresGrid.setPadding(new Insets(0, 40, 0, 40));
        scoresGrid.getStyleClass().add("scores-grid");

        addHeaderRow();

        // Load and show scores
        loadScores();
        refreshScores();

        // Back Button
        Button backBtn = new Button("Back");
        backBtn.getStyleClass().add("back-button");
        backBtn.setOnAction(e -> onBack.run());

        // Author
        Label footer = new Label("Author: PG1");
        footer.getStyleClass().add("author-label");

        // Root layout
        root = new VBox(15, titleBox, clearRow, scoresGrid, backBtn, footer);
        root.setAlignment(Pos.TOP_CENTER);
        root.getStyleClass().add("root");
    }

    private void addHeaderRow() {
        String[] headers = {"#", "Names", "Scores", "Configurations"};
        int[] widths = {50, 150, 120, 250};

        for (int i = 0; i < headers.length; i++) {
            Label lbl = new Label(headers[i]);
            lbl.getStyleClass().add("header-label");
            lbl.setPrefWidth(widths[i]);
            lbl.setAlignment(Pos.CENTER_LEFT);
            scoresGrid.add(lbl, i, 0);
        }
    }

    private void loadScores() {
        topScores = scoreManager.getHighScores();
        Collections.sort(topScores, new ScoreComparator());
    }

    private void refreshScores() {
        // remove old rows but keep header
        scoresGrid.getChildren().removeIf(node -> GridPane.getRowIndex(node) != null && GridPane.getRowIndex(node) > 0);

        for (int i = 0; i < topScores.size(); i++) {
            Score s = topScores.get(i);

            Label rank = new Label("(" + (i + 1) + ")");
            rank.setPrefWidth(50);

            Label name = new Label(s.getName());
            name.setPrefWidth(150);

            Label scoreLabel = new Label(s.getScore() > 0 ? String.valueOf(s.getScore()) : "-");
            scoreLabel.setPrefWidth(120);

            Label config = new Label(s.getConfig() != null ? s.getConfig() : "-");
            config.setPrefWidth(250);

            scoresGrid.add(rank, 0, i + 1);
            scoresGrid.add(name, 1, i + 1);
            scoresGrid.add(scoreLabel, 2, i + 1);
            scoresGrid.add(config, 3, i + 1);
        }
    }

    /** Clear all high scores persistently */
    private void clearTopScores() {
        scoreManager.clearHighScores(); // clears in memory and persists
        loadScores();                   // reload empty list
        refreshScores();                // refresh UI immediately
    }

    @Override
    public Pane getRoot() {
        return root;
    }
}
