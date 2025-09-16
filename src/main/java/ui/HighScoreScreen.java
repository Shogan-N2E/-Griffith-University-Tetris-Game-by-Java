package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.control.ScrollPane;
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

        // Wrap GridPane in VBox to center horizontally
        VBox tableWrapper = new VBox(scoresGrid);
        tableWrapper.setAlignment(Pos.TOP_CENTER); // horizontal center
        tableWrapper.setPadding(new Insets(0, 0, 0, 0));

        // Wrap VBox in vertical ScrollPane
        ScrollPane scrollPane = new ScrollPane(tableWrapper);
        scrollPane.setFitToWidth(false); // important: don't stretch GridPane
        scrollPane.setFitToHeight(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: #dfeff5;");
        scrollPane.setPrefHeight(550); // max height for scrolling
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER); // hide horizontal scrollbar

        // Bottom bar with Back button and author label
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
    }

    private void addHeaderRow() {
        // Create an HBox for headers, same spacing as row HBoxes
        HBox headerRow = new HBox(10);
        headerRow.setAlignment(Pos.CENTER);
        headerRow.getStyleClass().add("header-row"); // optional, for styling

        Label rankHeader = new Label("#");
        rankHeader.setPrefWidth(100);
        rankHeader.setAlignment(Pos.CENTER);
        rankHeader.getStyleClass().add("header-label");

        Label nameHeader = new Label("Names");
        nameHeader.setPrefWidth(200);
        nameHeader.setAlignment(Pos.CENTER);
        nameHeader.getStyleClass().add("header-label");

        Label scoreHeader = new Label("Scores");
        scoreHeader.setPrefWidth(200);
        scoreHeader.setAlignment(Pos.CENTER);
        scoreHeader.getStyleClass().add("header-label");

        Label configHeader = new Label("Configurations");
        configHeader.setPrefWidth(300);
        configHeader.setAlignment(Pos.CENTER);
        configHeader.getStyleClass().add("header-label");

        // Add labels to HBox
        headerRow.getChildren().addAll(rankHeader, nameHeader, scoreHeader, configHeader);

        // Add HBox to GridPane spanning all columns
        scoresGrid.add(headerRow, 0, 0, 4, 1);
    }


    private void loadScores() {
        topScores = scoreManager.getHighScores();
        Collections.sort(topScores, new ScoreComparator());
        System.out.println("Loaded scores: " + topScores.size());
    }

    private void refreshScores() {
        // remove old rows but keep header
        scoresGrid.getChildren().removeIf(node -> GridPane.getRowIndex(node) != null && GridPane.getRowIndex(node) > 0);

        for (int i = 0; i < topScores.size(); i++) {
            Score s = topScores.get(i);

            // Create row container for styling
            HBox row = new HBox(0);
            row.setAlignment(Pos.CENTER);
            row.getStyleClass().add(i % 2 == 0 ? "row-blue" : "row-green"); // alternating colors

            Label rank = new Label("(" + (i + 1) + ")");
            rank.setPrefWidth(100);
            rank.getStyleClass().add("high-score-label");
            rank.setAlignment(Pos.CENTER);

            Label name = new Label(s.getName());
            name.setPrefWidth(200);
            name.getStyleClass().add("high-score-label");
            name.setAlignment(Pos.CENTER);

            Label scoreLabel = new Label(s.getScore() > 0 ? String.valueOf(s.getScore()) : "-");
            scoreLabel.setPrefWidth(200);
            scoreLabel.getStyleClass().add("high-score-label");
            scoreLabel.setAlignment(Pos.CENTER);

            Label config = new Label(s.getConfig() != null ? s.getConfig() : "-");
            config.setPrefWidth(300);
            config.getStyleClass().add("high-score-label");
            config.setAlignment(Pos.CENTER);

            // Add labels to row
            row.getChildren().addAll(rank, name, scoreLabel, config);

            // Add row to the GridPane
            scoresGrid.add(row, 0, i + 1, 4, 1); // span all 4 columns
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
