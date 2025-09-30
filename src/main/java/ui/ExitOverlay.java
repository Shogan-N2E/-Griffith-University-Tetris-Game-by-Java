package ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.TextAlignment;

public class ExitOverlay extends Pane {
    private Runnable onExit;
    private Runnable onCancel;

    private double dragOffsetX;
    private double dragOffsetY;

    public ExitOverlay() {
        setVisible(false);

        // Background dim layer
        Rectangle background = new Rectangle();
        background.setFill(Color.rgb(0, 0, 0, 0.5));
        background.widthProperty().bind(widthProperty());
        background.heightProperty().bind(heightProperty());

        // Dialog content
        Image loadingImage = new Image(getClass().getResource("/assets/images/Exit.gif").toExternalForm());
        ImageView loadingView = new ImageView(loadingImage);
        loadingView.setFitWidth(100);
        loadingView.setFitHeight(100);
        loadingView.setPreserveRatio(true);

        Label messageLabel = new Label("Are you sure to stop the Game?");
        messageLabel.getStyleClass().add("pause-message-label");
        messageLabel.setWrapText(true);
        messageLabel.setTextAlignment(TextAlignment.CENTER);
        messageLabel.setMaxWidth(400);

        Button yesBtn = new Button("Yes");
        yesBtn.getStyleClass().add("pause-yes-button");
        yesBtn.setOnAction(e -> { if (onExit != null) onExit.run(); });

        Button noBtn = new Button("No");
        noBtn.getStyleClass().add("pause-no-button");
        noBtn.setOnAction(e -> { if (onCancel != null) onCancel.run(); });

        HBox buttonBox = new HBox(20, yesBtn, noBtn);
        buttonBox.setAlignment(Pos.CENTER);

        VBox textBox = new VBox(20, messageLabel, buttonBox);
        textBox.setAlignment(Pos.CENTER);

        HBox dialogContent = new HBox(15, loadingView, textBox);
        dialogContent.setAlignment(Pos.CENTER);
        dialogContent.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-border-color: black; -fx-border-width: 2;");

        // Make dialog movable
        dialogContent.setOnMousePressed((MouseEvent e) -> {
            dragOffsetX = e.getSceneX() - dialogContent.getLayoutX();
            dragOffsetY = e.getSceneY() - dialogContent.getLayoutY();
        });

        dialogContent.setOnMouseDragged((MouseEvent e) -> {
            dialogContent.setLayoutX(e.getSceneX() - dragOffsetX);
            dialogContent.setLayoutY(e.getSceneY() - dragOffsetY);
        });

        getChildren().addAll(background, dialogContent);

        // Initial position
        dialogContent.setLayoutX(50);
        dialogContent.setLayoutY(150);
    }

    public void setOnExit(Runnable onExit) { this.onExit = onExit; }
    public void setOnCancel(Runnable onCancel) { this.onCancel = onCancel; }
}
