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

    private Text playerTypeText;
    private Text initialLevelText;
    private Text currentLevelText;
    private Text lineClearedText;
    private Text scoreText;
    private Text nextBlockText;
    private StackPane nextBlockPlaceholder;

    // New for pause message
    private StackPane messageOverlay;
    private Text messageText;

    public ControlPanel() {
        this("Player1"); // Default to Player1
    }

    public ControlPanel(String playerName) {
        getStyleClass().add("control-panel");
        setAlignment(Pos.TOP_CENTER);
        setSpacing(15);

        // Player info section
        Text playerInfoTitle = createStyledText("Game Info: (" + playerName + ")", "player-info-title");

        playerTypeText = createStyledText("Player Type: Human", "player-info-text");
        initialLevelText = createStyledText("Initial Level: 1", "player-info-text");
        currentLevelText = createStyledText("Current Level: 1", "player-info-text");
        lineClearedText = createStyledText("Line Cleared: 0", "player-info-text");

        // --- put player info directly on controlPanel to avoid resizing issue ---
        getChildren().addAll(playerInfoTitle, playerTypeText, initialLevelText, currentLevelText, lineClearedText);

        // Score section
        scoreText = createStyledText("Score: 0", "score-text");
        getChildren().add(scoreText);

        // Next tetromino section
        nextBlockText = createStyledText("Next Tetromino:", "next-block-text");
        getChildren().add(nextBlockText);

        // Placeholder for next tetromino block
        nextBlockPlaceholder = new StackPane();
        nextBlockPlaceholder.getStyleClass().add("next-block-placeholder");
        nextBlockPlaceholder.setPrefSize(50, 50);

        // Light green background box with border
        Rectangle background = new Rectangle(50, 50, Color.LIGHTGREEN);
        background.setStroke(Color.BLACK);
        background.setStrokeWidth(2);
        nextBlockPlaceholder.getChildren().add(background);

        // Make placeholder square and scale with panel width
        nextBlockPlaceholder.prefWidthProperty().bind(Bindings.divide(widthProperty(), 3));
        nextBlockPlaceholder.prefHeightProperty().bind(nextBlockPlaceholder.prefWidthProperty());

        getChildren().add(nextBlockPlaceholder);

        // Message overlay
        messageOverlay = new StackPane();
        messageOverlay.setPickOnBounds(false); // allows clicks to pass through
        messageOverlay.setVisible(false);      // hidden by default
        messageOverlay.setMouseTransparent(true);

        messageText = createStyledText("", "paused-message");
        messageText.setTextAlignment(TextAlignment.CENTER);
        messageOverlay.getChildren().add(messageText);

        // Overlay must be added last so it appears on top
        getChildren().add(messageOverlay);
    }

    private Text createStyledText(String content, String styleClass) {
        Text text = new Text(content);
        text.getStyleClass().add(styleClass);
        return text;
    }

    /** Updates the next tetromino preview */
    // Add a helper to reset next-block preview cleanly
    public void setNextBlock(Rectangle[] blocks) {
        // Clear previous blocks but keep background rectangle
        nextBlockPlaceholder.getChildren().setAll(nextBlockPlaceholder.getChildren().get(0));

        // Center the blocks inside the placeholder
        if (blocks != null) {
            for (Rectangle block : blocks) {
                // Create a new rectangle for preview (avoid rebinding game rectangles)
                Rectangle preview = new Rectangle();
                preview.widthProperty().bind(nextBlockPlaceholder.prefWidthProperty().divide(4));
                preview.heightProperty().bind(nextBlockPlaceholder.prefHeightProperty().divide(4));
                preview.setFill(block.getFill());
                preview.setStroke(block.getStroke());
                nextBlockPlaceholder.getChildren().add(preview);
            }
        }
    }

    /** Updates the game score */
    public void setScore(int score) {
        scoreText.setText("Score: " + score);
        scoreText.getStyleClass().add("score-text");
    }

    /** Updates the current level */
    public void setLevel(int level) {
        currentLevelText.setText("Current Level: " + level);
    }

    /** Updates the initial level */
    public void setInitialLevel(int level) {
        initialLevelText.setText("Initial Level: " + level);
    }

    /** Updates the player type */
    public void setPlayerType(String type) {
        playerTypeText.setText("Player Type: " + type);
    }

    /** Updates the line cleared count */
    public void setLineCleared(int count) {
        lineClearedText.setText("Line Cleared: " + count);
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