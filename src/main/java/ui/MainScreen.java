package ui;

import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Pane;
import javafx.scene.text.Text;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class MainScreen {
    private final VBox root;

    public MainScreen(Runnable onPlay, Runnable onConfig, Runnable onHighScore, Runnable onExit) {
        // Title
        Text title = new Text("Main Menu");
        title.getStyleClass().add("title-text");

        // Buttons
        Button playBtn = new Button("Play");
        playBtn.getStyleClass().add("menu-button");

        Button configBtn = new Button("Configuration");
        configBtn.getStyleClass().add("menu-button");

        Button highScoreBtn = new Button("High Scores"); // corrected text
        highScoreBtn.getStyleClass().add("menu-button");

        Button exitBtn = new Button("Exit");
        exitBtn.getStyleClass().add("menu-button");

        // Button actions
        playBtn.setOnAction(e -> onPlay.run());
        configBtn.setOnAction(e -> onConfig.run());
        highScoreBtn.setOnAction(e -> onHighScore.run());
        exitBtn.setOnAction(e -> onExit.run());

        // Layout
        root = new VBox(25, title, playBtn, configBtn, highScoreBtn, exitBtn);
        root.getStyleClass().add("main-screen");
    }

    public Pane getRoot() {
        return root;
    }
}
