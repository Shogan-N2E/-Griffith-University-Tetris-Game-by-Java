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
import java.util.ArrayList;

public class HighScoreScreen extends ScreenBase {
    private VBox root;
    private GridPane scoresGrid;
    private List<Score> topScores;

    public HighScoreScreen(Runnable onBack) {

        // Title (centered, lowered a bit with padding)
        Label title = new Label("High Scores");
        title.getStyleClass().add("title-text");

        VBox titleBox = new VBox(title);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.setPadding(new Insets(20, 0, 10, 0)); // push it down a bit

        // Clear button (right aligned under title)
        Button clearBtn = new Button("Clear High Score");
        clearBtn.getStyleClass().add("clear-btn");
        clearBtn.setOnAction(e -> clearTopScores());

        HBox clearRow = new HBox(clearBtn);
        clearRow.setAlignment(Pos.CENTER_RIGHT);
        clearRow.setPadding(new Insets(0, 40, 10, 40));

        // Header grid
        scoresGrid = new GridPane();
        scoresGrid.setHgap(20);
        scoresGrid.setVgap(10);
        scoresGrid.setPadding(new Insets(0, 40, 0, 40)); // add margins from window
        scoresGrid.getStyleClass().add("scores-grid");

        addHeaderRow();

        // Load scores + data
        loadScores();
        refreshScores();

        // Back button
        Button backBtn = new Button("Back");
        backBtn.getStyleClass().add("back-button");
        backBtn.setOnAction(e -> onBack.run());

        // Author
        Label footer = new Label("Author: PG1");
        footer.getStyleClass().add("author-label");

        // Root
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
        topScores = new ScoreManager().getHighScores();

        if (topScores == null || topScores.isEmpty()) {
            topScores = new ArrayList<>();
            topScores.add(new Score("Tom", 869613, "8*15(10) External Double"));
            topScores.add(new Score("Anna", 754231, "8*15(10) AI Double"));
            topScores.add(new Score("Jerry", 623157, "10*20(2) AI Single"));
            topScores.add(new Score("Steven", 413218, "13*25(10) Human Single"));
        }
        while (topScores.size() < 10) {
            topScores.add(new Score("-", 0, "-"));
        }
        Collections.sort(topScores, new ScoreComparator());
    }

    private void refreshScores() {
        // clear old rows but keep header
        scoresGrid.getChildren().removeIf(node -> GridPane.getRowIndex(node) != null && GridPane.getRowIndex(node) > 0);

        for (int i = 0; i < topScores.size(); i++) {
            Score s = topScores.get(i);

            Label rank = new Label("(" + (i + 1) + ")");
            rank.setPrefWidth(50);

            Label name = new Label(s.getName());
            name.setPrefWidth(150);

            Label score = new Label(s.getScore() > 0 ? String.valueOf(s.getScore()) : "-");
            score.setPrefWidth(120);

            Label config = new Label(s.getConfig() != null ? s.getConfig() : "-");
            config.setPrefWidth(250);

            scoresGrid.add(rank, 0, i + 1);
            scoresGrid.add(name, 1, i + 1);
            scoresGrid.add(score, 2, i + 1);
            scoresGrid.add(config, 3, i + 1);
        }
    }

    private void clearTopScores() {
        topScores.clear();
        for (int i = 0; i < 10; i++) {
            topScores.add(new Score("-", 0, "-"));
        }
        refreshScores();
    }

    @Override
    public Pane getRoot() {
        return root;
    }
}
