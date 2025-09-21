package ui;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.geometry.Pos;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import logic.ScoreManager;
import logic.Score;

/**
 * ScoreDisplay component for showing game statistics.
 * Automatically updates score, level, and lines cleared based on ScoreManager.
 * Level increases every 10 lines cleared.
 * Integrates with HighScoreScreen through ScoreDialog.
 */
public class ScoreDisplay extends VBox {
    // Reactive properties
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

    private final ScoreManager scoreManager;
    private final int playerIndex;
    private final Stage parentStage;
    private final Score.ScoreConfig scoreConfig; // typed config

    public ScoreDisplay(ScoreManager scoreManager, int playerIndex, Stage parentStage, Score.ScoreConfig scoreConfig) {
        this.scoreManager = scoreManager;
        this.playerIndex = playerIndex;
        this.parentStage = parentStage;
        this.scoreConfig = scoreConfig;

        initializeUI();
        bindPropertiesToUI();
        applyStyles();
        updateFromScoreManager();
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
                playerTypeText,
                initialLevelText,
                levelText,
                linesClearedText,
                scoreText
        );
    }

    private void bindPropertiesToUI() {
        scoreText.textProperty().bind(score.asString("Score: %d"));
        levelText.textProperty().bind(level.asString("Current Level: %d"));
        initialLevelText.textProperty().bind(initialLevel.asString("Initial Level: %d"));
        linesClearedText.textProperty().bind(linesCleared.asString("Lines Cleared: %d"));

        playerType.addListener((obs, oldVal, newVal) ->
                playerTypeText.setText("Player Type: " + newVal)
        );
        playerTypeText.setText("Player Type: " + playerType.get());
    }

    private void applyStyles() {
        getStyleClass().add("score-display");

        scoreText.getStyleClass().add("score-text");
        levelText.getStyleClass().add("level-text");
        initialLevelText.getStyleClass().add("initial-level-text");
        linesClearedText.getStyleClass().add("lines-cleared-text");
        playerTypeText.getStyleClass().add("player-type-text");
    }

    /** --- Call this after each move/line cleared to refresh display --- */
    public void updateFromScoreManager() {
        int currentScore = scoreManager.getScore(playerIndex);
        int totalLines = scoreManager.getTotalLinesCleared(playerIndex);
        int currentLevel = scoreConfig.getInitLevel() + totalLines / 10; // level up every 10 lines

        score.set(currentScore);
        linesCleared.set(totalLines);
        level.set(currentLevel);
    }

    /**
     * Check if current score qualifies for high score and show dialog if it does
     */
    public void checkAndShowHighScoreDialog() {
        if (scoreManager.isTopScore(playerIndex)) { // Changed from isHighScore to isTopScore
            ScoreDialog dialog = new ScoreDialog(scoreManager, playerIndex, scoreConfig);
            dialog.initOwner(parentStage);
            dialog.showAndWait();
        }
    }

    /** --- Reset display to initial state --- */
    public void reset() {
        score.set(0);
        linesCleared.set(0);
        level.set(scoreConfig.getInitLevel());
    }

    // Property getters for external binding
    public IntegerProperty scoreProperty() { return score; }
    public IntegerProperty levelProperty() { return level; }
    public IntegerProperty initialLevelProperty() { return initialLevel; }
    public IntegerProperty linesClearedProperty() { return linesCleared; }
    public StringProperty playerTypeProperty() { return playerType; }

    // Get current score value
    public int getCurrentScore() {
        return score.get();
    }
}
