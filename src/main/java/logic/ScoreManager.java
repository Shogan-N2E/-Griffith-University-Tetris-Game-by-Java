package logic;

/**
 * ScoreManager tracks the player's score and level during the game.
 * It provides methods to add points, get current score and level,
 * and increase level based on game progress.
 */
public class ScoreManager {

    private int score;
    private int level;
    private int linesCleared;  // Track total cleared lines for level-up logic

    // Constants for scoring (can be adjusted)
    private static final int POINTS_PER_LINE = 100;
    private static final int LINES_PER_LEVEL = 10;

    /**
     * Constructor initializes score, level, and cleared lines.
     */
    public ScoreManager() {
        this.score = 0;
        this.level = 1;
        this.linesCleared = 0;
    }

    /**
     * Adds points to the current score.
     * @param points Number of points to add.
     */
    public void addScore(int points) {
        score += points;
    }

    /**
     * Adds cleared lines, updates score accordingly,
     * and checks if level should increase.
     * @param lines Number of lines cleared at once.
     */
    public void addClearedLines(int lines) {
        if (lines <= 0) return;

        linesCleared += lines;

        // Example scoring: more lines cleared at once = more points
        int pointsEarned = POINTS_PER_LINE * lines * lines;
        addScore(pointsEarned);

        // Check if player leveled up
        while (linesCleared >= level * LINES_PER_LEVEL) {
            levelUp();
        }
    }

    /**
     * Increases the level by one.
     */
    private void levelUp() {
        level++;
        System.out.println("Level up! Current level: " + level);
        // Additional actions on level up can be added here (e.g., speed increase)
    }

    /**
     * Gets the current score.
     * @return Current score.
     */
    public int getScore() {
        return score;
    }

    /**
     * Gets the current level.
     * @return Current level.
     */
    public int getLevel() {
        return level;
    }

    /**
     * Resets score, level, and lines cleared.
     */
    public void reset() {
        score = 0;
        level = 1;
        linesCleared = 0;
    }
}
