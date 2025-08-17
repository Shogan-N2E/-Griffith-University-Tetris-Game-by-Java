package ui;

import javafx.beans.binding.Bindings;
import javafx.geometry.Pos;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

/**
 * ControlPanel displays game information on the right side of the game board.
 * Shows the next tetromino preview (placeholder), current score, and current level.
 */
public class ControlPanel extends VBox {

    private Text nextBlockText;
    private Text scoreText;
    private Text levelText;
    private StackPane nextBlockPlaceholder;

    // New for pause message
    private StackPane messageOverlay;
    private Text messageText;

    public ControlPanel() {
        getStyleClass().add("control-panel");
        setAlignment(Pos.TOP_CENTER);
        setSpacing(25);

        // Initialize UI components
        nextBlockText = createStyledText("Next:", "next-block-text");
        scoreText = createStyledText("Score: 0", "score-text");
        levelText = createStyledText("Level: 1", "level-text");

        // Placeholder for next tetromino block
        nextBlockPlaceholder = new StackPane();
        nextBlockPlaceholder.getStyleClass().add("next-block-placeholder");
        nextBlockPlaceholder.setPrefSize(50, 50);

        // Light gray background box with border
        Rectangle background = new Rectangle(50, 50, Color.LIGHTGRAY);
        background.setStroke(Color.BLACK);
        background.setStrokeWidth(2);
        nextBlockPlaceholder.getChildren().add(background);

        // Make placeholder square and scale with panel width
        nextBlockPlaceholder.prefWidthProperty().bind(Bindings.divide(widthProperty(), 3));
        nextBlockPlaceholder.prefHeightProperty().bind(nextBlockPlaceholder.prefWidthProperty());

        // Message overlay
        messageOverlay = new StackPane();
        messageOverlay.setPickOnBounds(false); // allows clicks to pass through
        messageOverlay.setVisible(false);      // hidden by default
        messageOverlay.setMouseTransparent(true);

        messageText = createStyledText("", "paused-message");
        messageText.setTextAlignment(TextAlignment.CENTER);
        messageOverlay.getChildren().add(messageText);

        getChildren().addAll(nextBlockText, nextBlockPlaceholder, scoreText, levelText, messageOverlay);
    }

    private Text createStyledText(String content, String styleClass) {
        Text text = new Text(content);
        text.getStyleClass().add(styleClass);
        return text;
    }

    /** Updates the next tetromino preview */
    public void setNextBlock(Rectangle[] blocks) {
        // Clear previous blocks but keep background rectangle
        nextBlockPlaceholder.getChildren().retainAll(nextBlockPlaceholder.getChildren().get(0));

        // Center the blocks inside the placeholder
        if (blocks != null) {
            for (Rectangle block : blocks) {
                // Scale block size relative to placeholder
                block.widthProperty().bind(nextBlockPlaceholder.prefWidthProperty().divide(4));
                block.heightProperty().bind(nextBlockPlaceholder.prefHeightProperty().divide(4));
                nextBlockPlaceholder.getChildren().add(block);
            }
        }
    }

    /** Updates the game score */
    public void setScore(int score) {
        scoreText.setText("Score: " + score);
    }

    /** Updates the current level */
    public void setLevel(int level) {
        levelText.setText("Level: " + level);
    }

    /** Show floating pause message */
    public void showMessage(String message) {
        messageText.setText(message);
        messageOverlay.setVisible(true);
    }

    /** Clear the floating pause message */
    public void clearMessage() {
        messageText.setText("");
        messageOverlay.setVisible(false);
    }
}
