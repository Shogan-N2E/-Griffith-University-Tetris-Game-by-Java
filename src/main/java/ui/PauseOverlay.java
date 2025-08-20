package ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.TextAlignment;

public class PauseOverlay extends StackPane {

    // Flag to track if the game was paused via back button
    private boolean pausedByBack = false;

    // Getter for InputHandler to check back-button pause
    public boolean isBackPaused() {
        return pausedByBack;
    }

    public PauseOverlay(Runnable onYes, Runnable onNo) {
        setVisible(false); // Initially hidden

        // Semi-transparent full background overlay
        Rectangle background = new Rectangle();
        background.setFill(Color.rgb(0, 0, 0, 0.5));
        background.widthProperty().bind(widthProperty());
        background.heightProperty().bind(heightProperty());

        // Left side: pause animation
        Image loadingImage = new Image(getClass().getResource("/assets/images/Pause.gif").toExternalForm());
        ImageView loadingView = new ImageView(loadingImage);
        loadingView.setFitWidth(100);
        loadingView.setFitHeight(100);
        loadingView.setPreserveRatio(true);

        // Right side: message label
        Label messageLabel = new Label("Leave the game?");
        messageLabel.getStyleClass().add("pause-message-label");
        messageLabel.setWrapText(true);
        messageLabel.setTextAlignment(TextAlignment.CENTER);
        messageLabel.setMaxWidth(360); // slightly smaller than dialog width

        // Yes button setup
        Button yesBtn = new Button("Yes");
        yesBtn.getStyleClass().add("pause-yes-button");
        yesBtn.setOnAction(e -> onYes.run());

        // No button setup
        Button noBtn = new Button("No");
        noBtn.getStyleClass().add("pause-no-button");
        noBtn.setOnAction(e -> onNo.run());

        // Buttons layout
        HBox buttonBox = new HBox(20, yesBtn, noBtn);
        buttonBox.setAlignment(Pos.CENTER);

        // Message + buttons vertically
        VBox textBox = new VBox(20, messageLabel, buttonBox);
        textBox.setAlignment(Pos.CENTER);

        // Layout image + text box horizontally
        HBox dialogContent = new HBox(15, loadingView, textBox);
        dialogContent.setAlignment(Pos.CENTER);

        // Dialog box styling via CSS
        VBox dialogBox = new VBox(dialogContent);
        dialogBox.getStyleClass().add("dialog-box");
        dialogBox.setAlignment(Pos.CENTER);

        // Add background and dialog box to overlay
        getChildren().addAll(background, dialogBox);
        setAlignment(Pos.CENTER);
    }
}
