package ui;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import logic.ScoreManager;

public class ScoreDialog extends Stage {
    private final ScoreManager scoreManager;
    private final int playerIndex;
    private final String config;

    public ScoreDialog(ScoreManager scoreManager, int playerIndex, String config) {
        this.scoreManager = scoreManager;
        this.playerIndex = playerIndex;
        this.config = config;

        setTitle("High Score!");
        initModality(Modality.APPLICATION_MODAL);

        Label prompt = new Label("Player " + (playerIndex + 1) +
                "'s score is in the top scores. Please enter your name:");

        TextField nameField = new TextField();
        nameField.setPromptText("Enter name");

        Button okButton = new Button("OK");
        Button cancelButton = new Button("Cancel");

        okButton.setOnAction(e -> {
            String playerName = nameField.getText().trim();
            if (!playerName.isEmpty()) {
                scoreManager.submitHighScore(playerIndex, playerName, config);
            }
            close(); // close either way
        });

        cancelButton.setOnAction(e -> close());

        HBox buttonBox = new HBox(10, okButton, cancelButton);
        VBox root = new VBox(10, prompt, nameField, buttonBox);
        root.setPadding(new Insets(15));

        Scene scene = new Scene(root);
        setScene(scene);
    }
}
