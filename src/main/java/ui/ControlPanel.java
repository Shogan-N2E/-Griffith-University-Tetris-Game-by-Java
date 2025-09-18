package ui;

import javafx.beans.binding.Bindings;
import javafx.beans.property.IntegerProperty;
import javafx.geometry.Pos;
import javafx.scene.Group;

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
    private Text speedText;
    private Text nextBlockText;
    private Group nextBlockGroup; // replaces nextBlockPlaceholder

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

        // Speed section
        speedText = createStyledText("Speed: 0 ms/drop", "player-info-text");
        getChildren().add(speedText);

        // Next tetromino section
        nextBlockText = createStyledText("Next Tetromino:", "next-block-text");
        getChildren().add(nextBlockText);

        // Direct Group for Tetromino preview (no placeholder)
        nextBlockGroup = new Group();
        getChildren().add(nextBlockGroup);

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

    //** Updates the next tetromino preview with real shape */
    public void setNextBlock(Rectangle[] blocks, int[][] positions) {
        nextBlockGroup.getChildren().clear();

        if (blocks == null || positions == null || blocks.length == 0) return;

        // Compute bounding box
        double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE;
        double maxX = Double.MIN_VALUE, maxY = Double.MIN_VALUE;
        for (int[] pos : positions) {
            minX = Math.min(minX, pos[0]);
            minY = Math.min(minY, pos[1]);
            maxX = Math.max(maxX, pos[0]);
            maxY = Math.max(maxY, pos[1]);
        }

        double tetWidth = maxX - minX + 1;
        double tetHeight = maxY - minY + 1;

        // Decide maximum size for preview
        double maxSize = 50; // you can adjust as needed
        double cellSize = maxSize / Math.max(tetWidth, tetHeight);

        // Center offsets
        double offsetX = (maxSize - tetWidth * cellSize) / 2 - minX * cellSize;
        double offsetY = (maxSize - tetHeight * cellSize) / 2 - minY * cellSize;

        for (int i = 0; i < blocks.length; i++) {
            Rectangle r = blocks[i];
            r.setWidth(cellSize);
            r.setHeight(cellSize);
            r.setStroke(Color.BLACK);
            r.setStrokeWidth(Math.max(1, cellSize * 0.05));
            r.setTranslateX(positions[i][0] * cellSize + offsetX);
            r.setTranslateY(positions[i][1] * cellSize + offsetY);
            nextBlockGroup.getChildren().add(r);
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

    /** Updates the current drop speed */
    public void setSpeed(double msPerDrop) {
        speedText.setText("Speed: " + String.format("%.0f", msPerDrop) + " ms/drop");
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

    /* -------------------------
     * Binding helpers (for live updates)
     * ------------------------- */
    public void bindScore(IntegerProperty scoreProp) {
        if (scoreProp == null) return;
        scoreText.textProperty().bind(Bindings.concat("Score: ", scoreProp.asString()));
    }

    public void bindLevel(IntegerProperty levelProp) {
        if (levelProp == null) return;
        currentLevelText.textProperty().bind(Bindings.concat("Current Level: ", levelProp.asString()));
    }

    public void bindLinesCleared(IntegerProperty linesProp) {
        if (linesProp == null) return;
        lineClearedText.textProperty().bind(Bindings.concat("Line Cleared: ", linesProp.asString()));
    }
}
