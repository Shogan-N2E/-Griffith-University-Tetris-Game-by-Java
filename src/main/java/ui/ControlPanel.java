package ui;

import javafx.beans.binding.Bindings;
import javafx.beans.property.IntegerProperty;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import config.GameConfig;
import logic.ScoreManager;

/**
 * ControlPanel displays game info (score, level, next tetromino, etc.)
 * for each player. Compatible with refactored 2-player SceneManager.
 */
public class ControlPanel extends VBox {

    private final int playerIndex;
    private Text playerTypeText;
    private Text initialLevelText;
    private Text currentLevelText;
    private Text lineClearedText;
    private Text scoreText;
    private Text speedText;
    private Text nextBlockText;
    private Group nextBlockGroup;

    private StackPane messageOverlay;
    private Text messageText;

    public ControlPanel(int playerIndex) {
        this.playerIndex = playerIndex;
        getStyleClass().add("control-panel");
        setAlignment(Pos.TOP_CENTER);
        setSpacing(15);

        GameConfig config = GameConfig.getInstance();
        int initialLevelValue = config.getInitialLevel();
        String playerType = (playerIndex == 0) ? config.getPlayerOneType() : config.getPlayerTwoType();

        // Player info section
        Text playerInfoTitle = createStyledText("Game Info (Player " + (playerIndex + 1) + ")", "player-info-title");
        playerTypeText = createStyledText("Player Type: " + playerType, "player-info-text");
        initialLevelText = createStyledText("Initial Level: " + initialLevelValue, "player-info-text");
        currentLevelText = createStyledText("Current Level: " + initialLevelValue, "player-info-text");
        lineClearedText = createStyledText("Line Cleared: 0", "player-info-text");

        getChildren().addAll(playerInfoTitle, playerTypeText, initialLevelText, currentLevelText, lineClearedText);

        // Score section
        scoreText = createStyledText("Score: 0", "score-text");
        getChildren().add(scoreText);

        // Speed section
        speedText = createStyledText("Speed: 0 ms/drop", "player-info-text");
        getChildren().add(speedText);

        // Next tetromino preview
        nextBlockText = createStyledText("Next Tetromino:", "next-block-text");
        nextBlockGroup = new Group();
        getChildren().addAll(nextBlockText, nextBlockGroup);

        // Pause message overlay
        messageOverlay = new StackPane();
        messageOverlay.setPickOnBounds(false);
        messageOverlay.setVisible(false);
        messageOverlay.setMouseTransparent(true);

        messageText = createStyledText("", "paused-message");
        messageText.setTextAlignment(TextAlignment.CENTER);
        messageOverlay.getChildren().add(messageText);
        getChildren().add(messageOverlay);
    }

    private Text createStyledText(String content, String styleClass) {
        Text text = new Text(content);
        text.getStyleClass().add(styleClass);
        return text;
    }

    /** Update next tetromino preview */
    public void setNextBlock(Rectangle[] blocks, int[][] positions) {
        nextBlockGroup.getChildren().clear();
        if (blocks == null || positions == null || blocks.length == 0) return;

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
        double maxSize = 50;
        double cellSize = maxSize / Math.max(tetWidth, tetHeight);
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

    // --- Score, level, lines ---
    public void setScore(int score) {
        scoreText.setText("Score: " + score);
    }

    public void setLevel(int level) {
        currentLevelText.setText("Current Level: " + level);
    }

    public void setInitialLevel(int level) {
        initialLevelText.setText("Initial Level: " + level);
    }

    public void setPlayerType(String type) {
        playerTypeText.setText("Player Type: " + type);
    }

    public void setLineCleared(int count) {
        lineClearedText.setText("Line Cleared: " + count);
    }

    public void setSpeed(double msPerDrop) {
        speedText.setText("Speed: " + String.format("%.0f", msPerDrop) + " ms/drop");
    }

    public void showMessage(String message) {
        messageText.setText(message);
        messageOverlay.setVisible(true);
    }

    public void clearMessage() {
        messageText.setText("");
        messageOverlay.setVisible(false);
    }

    // --- Bindings to ScoreManager ---
    public void bindScoreManager(ScoreManager scoreManager, int playerIndex) {
        if (scoreManager == null) return;
        // Bind individual properties
        scoreText.textProperty().bind(Bindings.concat("Score: ", scoreManager.scoreProperty(playerIndex).asString()));
        currentLevelText.textProperty().bind(Bindings.concat("Current Level: ", scoreManager.levelProperty(playerIndex).asString()));
        lineClearedText.textProperty().bind(Bindings.concat("Line Cleared: ", scoreManager.linesClearedProperty(playerIndex).asString()));
        setInitialLevel(scoreManager.getInitialLevel(playerIndex));
    }
}
