package ui;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Pane;

public class GameBoard {
    private VBox root;

    public GameBoard() {
        Label label = new Label("Game Board - Gameplay here");
        Button backBtn = new Button("Back to Main Menu");
        backBtn.setOnAction(e -> SceneManager.showStartScreen());

        root = new VBox(20, label, backBtn);
        root.setStyle("-fx-alignment: center; -fx-padding: 50;");
    }

    public Pane getRoot() {
        return root;
    }
}

