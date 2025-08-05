package ui;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Pane;

public class ConfigurationScreen {
    private VBox root;

    public ConfigurationScreen(Runnable onBack) {
        Label label = new Label("Configuration (dummy data)");
        Button backBtn = new Button("Back");
        backBtn.setOnAction(e -> onBack.run());

        root = new VBox(20, label, backBtn);
        root.setStyle("-fx-alignment: center; -fx-padding: 50;");
    }

    public Pane getRoot() {
        return root;
    }
}

