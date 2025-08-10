
package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class PauseOverlay extends StackPane {

    public PauseOverlay(Runnable onYes, Runnable onNo) {
        setVisible(false); // Initially hidden

        // Semi-transparent full background overlay
        Rectangle background = new Rectangle(393, 852, Color.rgb(0, 0, 0, 0.5));

        // Left side: loading image (pause animation)
        Image loadingImage = new Image(getClass().getResource("/assets/images/Pause.gif").toExternalForm());
        ImageView loadingView = new ImageView(loadingImage);
        loadingView.setFitWidth(100);
        loadingView.setFitHeight(100);
        loadingView.setPreserveRatio(true);

        // Right side: message label
        Label messageLabel = new Label("Leave the game?");
        messageLabel.getStyleClass().add("pauseMessageLabel");
        messageLabel.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        messageLabel.setTextFill(Color.BLACK);

        // Yes button setup
        Button yesBtn = new Button("Yes");
        yesBtn.getStyleClass().add("pauseYesButton");
        yesBtn.setOnAction(e -> {
            System.out.println("Main Menu");
            onYes.run();  // Execute Yes callback
        });

        // No button setup
        Button noBtn = new Button("No");
        noBtn.getStyleClass().add("pauseNoButton");
        noBtn.setOnAction(e -> onNo.run());  // Execute No callback

        // Buttons spacing and alignment
        HBox buttonBox = new HBox(20, yesBtn, noBtn);
        buttonBox.setAlignment(Pos.CENTER);

        // Grouping message label and buttons vertically
        VBox textBox = new VBox(20, messageLabel, buttonBox);
        textBox.setAlignment(Pos.CENTER);

        // Layout image and text box side by side
        HBox dialogContent = new HBox(15, loadingView, textBox);
        dialogContent.setAlignment(Pos.CENTER);

        // Styling the small white dialog box
        VBox dialogBox = new VBox(dialogContent);
        dialogBox.setAlignment(Pos.CENTER);
        dialogBox.setPadding(new Insets(20));
        dialogBox.setBackground(new Background(
                new BackgroundFill(Color.WHITE, new CornerRadii(10), Insets.EMPTY)
        ));
        dialogBox.setBorder(new Border(
                new BorderStroke(Color.GRAY, BorderStrokeStyle.SOLID, new CornerRadii(10), BorderWidths.DEFAULT)
        ));

        // Limit dialog size
        dialogBox.setMaxWidth(300);
        dialogBox.setMaxHeight(150);

        // Add background overlay and dialog box to PauseOverlay StackPane
        getChildren().addAll(background, dialogBox);
        setAlignment(Pos.CENTER);
    }
}
