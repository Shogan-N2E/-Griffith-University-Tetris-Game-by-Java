package logic;

/**
 * Placeholder Score class
 * Stores player name, score, and current level (for runtime display on ControlPanel)
 */
public class Score {
    private String name;
    private int score;
    private int level; // TODO: used for current player display only

    // TODO: Add additional fields from JSON config if needed (fieldWidth, playerType, etc.)

    public Score(String name, int score, int level) {
        this.name = name;
        this.score = score;
        this.level = level;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }

    @Override
    public String toString() {
        return name + " - " + score + " (Level " + level + ")";
        // TODO: append other config info if needed
    }

    // Sample scores for testing
    public static Score[] sampleScores() {
        return new Score[] {
                new Score("Player1", 1200, 3),
                new Score("Player2", 900, 2),
                new Score("Player3", 1500, 5)
        };
    }
}
