package ui;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.geometry.Pos;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

/**
 * ScoreDisplay component for showing game statistics.
 * Uses JavaFX properties for reactive updates.
 */
public class ScoreDisplay extends VBox {
    // Properties for reactive binding
    private final IntegerProperty score = new SimpleIntegerProperty(0);
    private final IntegerProperty level = new SimpleIntegerProperty(1);
    private final IntegerProperty initialLevel = new SimpleIntegerProperty(1);
    private final IntegerProperty linesCleared = new SimpleIntegerProperty(0);
    private final StringProperty playerType = new SimpleStringProperty("Human");

    // UI elements
    private Text scoreText;
    private Text levelText;
    private Text initialLevelText;
    private Text linesClearedText;
    private Text playerTypeText;

    public ScoreDisplay() {
        initializeUI();
        bindPropertiesToUI();
        applyStyles();
    }

    private void initializeUI() {
        setAlignment(Pos.TOP_LEFT);
        setSpacing(8);

        scoreText = new Text();
        levelText = new Text();
        initialLevelText = new Text();
        linesClearedText = new Text();
        playerTypeText = new Text();

        getChildren().addAll(
                playerTypeText, initialLevelText, levelText,
                linesClearedText, scoreText
        );
    }

    private void bindPropertiesToUI() {
        // Bind text properties to the values with appropriate prefixes
        scoreText.textProperty().bind(score.asString("Score: %d"));
        levelText.textProperty().bind(level.asString("Current Level: %d"));
        initialLevelText.textProperty().bind(initialLevel.asString("Initial Level: %d"));
        linesClearedText.textProperty().bind(linesCleared.asString("Lines Cleared: %d"));

        // For StringProperty, we need to manually create the binding
        playerType.addListener((observable, oldValue, newValue) -> {
            playerTypeText.setText("Player Type: " + newValue);
        });
        playerTypeText.setText("Player Type: " + playerType.get()); // Initial value
    }

    private void applyStyles() {
        getStyleClass().add("score-display");

        // Add style classes to text elements for CSS styling
        scoreText.getStyleClass().add("score-text");
        levelText.getStyleClass().add("level-text");
        initialLevelText.getStyleClass().add("initial-level-text");
        linesClearedText.getStyleClass().add("lines-cleared-text");
        playerTypeText.getStyleClass().add("player-type-text");
    }

    // Property getters for external binding
    public IntegerProperty scoreProperty() { return score; }
    public IntegerProperty levelProperty() { return level; }
    public IntegerProperty initialLevelProperty() { return initialLevel; }
    public IntegerProperty linesClearedProperty() { return linesCleared; }
    public StringProperty playerTypeProperty() { return playerType; }

    // Convenience methods
    public void updateFromScoreManager(logic.ScoreManager scoreManager, int playerIndex) {
        score.set(scoreManager.getScore(playerIndex));
        linesCleared.set(scoreManager.getLinesCleared(playerIndex));
        // Note: Level management would need to be implemented based on lines cleared
    }

    public void reset() {
        score.set(0);
        linesCleared.set(0);
        level.set(initialLevel.get());
    }
}