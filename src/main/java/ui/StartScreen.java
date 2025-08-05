package ui;

/* a sample to get the game start */

import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Pane;

public class StartScreen {
    private final VBox root;

    public StartScreen(Runnable onPlay, Runnable onConfig, Runnable onHighScore, Runnable onExit) {
        Button playBtn = new Button("Play");
        Button configBtn = new Button("Configuration");
        Button highScoreBtn = new Button("High Score");
        Button exitBtn = new Button("Exit");

        playBtn.setOnAction(e -> onPlay.run());
        configBtn.setOnAction(e -> onConfig.run());
        highScoreBtn.setOnAction(e -> onHighScore.run());
        exitBtn.setOnAction(e -> onExit.run());

        root = new VBox(15, playBtn, configBtn, highScoreBtn, exitBtn);
        root.setStyle("-fx-alignment: center; -fx-padding: 50;");
    }

    public Pane getRoot() {
        return root;
    }
}

