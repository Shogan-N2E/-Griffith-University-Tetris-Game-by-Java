package ui;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Pane;
import javafx.scene.text.Text;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.net.URL;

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
        exitBtn.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.NONE); // remove default icon
            alert.setTitle("Exit Game");
            alert.setHeaderText(null); // remove default header text

            // Add stylesheet
            alert.getDialogPane().getStylesheets().add(
                    getClass().getResource("/assets/css/style.css").toExternalForm()
            );

            // Create custom content VBox with logo and message
            ImageView logo = null;
            URL imageUrl = getClass().getResource("/assets/images/Exit.png");
            if (imageUrl != null) {
                logo = new ImageView(new Image(imageUrl.toExternalForm()));
                logo.setFitWidth(100);
                logo.setFitHeight(100);
                logo.setPreserveRatio(true);
            } else {
                System.err.println("Exit.png not found in resources!");
            }

            Text message = new Text("Are you sure you want to exit?");
            message.getStyleClass().add("pause-message-label");

            VBox contentBox;
            if (logo != null) {
                contentBox = new VBox(10, logo, message); // spacing 10
            } else {
                contentBox = new VBox(10, message);
            }
            contentBox.setStyle("-fx-alignment: center;");   // center alignment
            alert.getDialogPane().setContent(contentBox);

            // Add buttons
            ButtonType yesButton = new ButtonType("Yes", ButtonBar.ButtonData.OK_DONE);
            ButtonType noButton = new ButtonType("No", ButtonBar.ButtonData.CANCEL_CLOSE);
            alert.getButtonTypes().setAll(yesButton, noButton);

            // Style the dialog itself
            alert.getDialogPane().getStyleClass().add("exit-dialog");

            // Style buttons after Alert is rendered
            Platform.runLater(() -> {
                Button yesBtn = (Button) alert.getDialogPane().lookupButton(yesButton);
                Button noBtn = (Button) alert.getDialogPane().lookupButton(noButton);
                if (yesBtn != null) yesBtn.getStyleClass().add("pause-yes-button");
                if (noBtn != null) noBtn.getStyleClass().add("pause-no-button");
            });

            // Show the Alert and handle response
            alert.showAndWait().ifPresent(response -> {
                if (response == yesButton) Platform.exit();
            });
        });

        // Layout
        root = new VBox(25, title, playBtn, configBtn, highScoreBtn, exitBtn);
        root.getStyleClass().add("main-screen");
    }

    public Pane getRoot() {
        return root;
    }
}
