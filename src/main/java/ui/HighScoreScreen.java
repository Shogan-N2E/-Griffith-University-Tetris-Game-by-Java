package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.control.ScrollPane;
import javafx.application.Platform;
import logic.Score;
import logic.ScoreManager;

import java.util.Comparator;
import java.util.stream.Collectors;
import java.util.List;

public class HighScoreScreen extends ScreenBase {

    private VBox root;
    private GridPane scoresGrid;
    private ScoreManager scoreManager;
    private List<Score> topScores;

    public HighScoreScreen(ScoreManager scoreManager, Runnable onBack) {
        this.scoreManager = scoreManager; // shared instance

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
        scoresGrid.setVgap(20);
        scoresGrid.setPadding(new Insets(0, 40, 0, 40));
        scoresGrid.getStyleClass().add("scores-grid");

        addHeaderRow();

        // Wrap GridPane in VBox for centering
        VBox tableWrapper = new VBox(scoresGrid);
        tableWrapper.setAlignment(Pos.TOP_CENTER);
        tableWrapper.setPadding(new Insets(0));

        ScrollPane scrollPane = new ScrollPane(tableWrapper);
        scrollPane.setFitToWidth(false);
        scrollPane.setFitToHeight(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: #dfeff5;");
        scrollPane.setPrefHeight(500);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        // Bottom bar
        Button backBtn = new Button("Back");
        backBtn.getStyleClass().add("back-button");
        backBtn.setOnAction(e -> onBack.run());

        Label footer = new Label("Author: PG1");
        footer.getStyleClass().add("author-label");

        VBox bottomBar = new VBox(10, backBtn, footer);
        bottomBar.setAlignment(Pos.CENTER);
        bottomBar.setPadding(new Insets(10, 0, 20, 0));

        // Root layout
        root = new VBox(15, titleBox, clearRow, scrollPane, bottomBar);
        root.setAlignment(Pos.TOP_CENTER);
        root.getStyleClass().add("root");

        // --- Hook for auto-refresh ---
        scoreManager.setOnScoresUpdated(() ->
                Platform.runLater(() -> {
                    loadScores();
                    refreshScores();
                })
        );

        // Initial load
        loadScores();
        refreshScores();
    }

    private void addHeaderRow() {
        HBox headerRow = new HBox(10);
        headerRow.setAlignment(Pos.CENTER);
        headerRow.getStyleClass().add("header-row");

        Label rankHeader = new Label("#");
        rankHeader.setPrefWidth(100);
        rankHeader.setAlignment(Pos.CENTER);
        rankHeader.getStyleClass().add("header-label");

        Label nameHeader = new Label("Name");
        nameHeader.setPrefWidth(200);
        nameHeader.setAlignment(Pos.CENTER);
        nameHeader.getStyleClass().add("header-label");

        Label scoreHeader = new Label("Score");
        scoreHeader.setPrefWidth(200);
        scoreHeader.setAlignment(Pos.CENTER);
        scoreHeader.getStyleClass().add("header-label");

        Label configHeader = new Label("Config");
        configHeader.setPrefWidth(300);
        configHeader.setAlignment(Pos.CENTER);
        configHeader.getStyleClass().add("header-label");

        headerRow.getChildren().addAll(rankHeader, nameHeader, scoreHeader, configHeader);
        scoresGrid.add(headerRow, 0, 0, 4, 1);
    }

    public void loadScores() {
        topScores = scoreManager.getHighScores().stream()
                .sorted(Comparator.comparingInt(Score::getScore)
                        .reversed() // primary: descending score
                        .thenComparing(Score::getName)) // tie-breaker: alphabetical order
                .collect(Collectors.toList());
    }


    public void refreshScores() {
        // Clear old rows except header
        scoresGrid.getChildren().removeIf(node ->
                node instanceof HBox && !node.getStyleClass().contains("header-row")
        );

        // Always show exactly 10 rows
        for (int i = 0; i < 10; i++) {
            Score s = (i < topScores.size()) ? topScores.get(i) : null;

            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER);
            row.getStyleClass().add(i % 2 == 0 ? "row-blue" : "row-green");

            Label rank = new Label("(" + (i + 1) + ")");
            rank.setPrefWidth(100);
            rank.setAlignment(Pos.CENTER);
            rank.getStyleClass().add("high-score-label");

            Label name = new Label(s != null ? s.getName() : "---");
            name.setPrefWidth(200);
            name.setAlignment(Pos.CENTER);
            name.getStyleClass().add("high-score-label");

            Label scoreLabel = new Label(s != null ? String.valueOf(s.getScore()) : "0");
            scoreLabel.setPrefWidth(200);
            scoreLabel.setAlignment(Pos.CENTER);
            scoreLabel.getStyleClass().add("high-score-label");

            Label config = new Label(s != null && s.getConfig() != null ? s.getConfig().toString() : "---");
            config.setPrefWidth(300);
            config.setAlignment(Pos.CENTER);
            config.getStyleClass().add("high-score-label");

            row.getChildren().addAll(rank, name, scoreLabel, config);
            scoresGrid.add(row, 0, i + 1, 4, 1);
        }
    }

    private void clearTopScores() {
        scoreManager.clearHighScores();
        loadScores();
        refreshScores();
    }

    @Override
    public Pane getRoot() {
        return root;
    }
}
