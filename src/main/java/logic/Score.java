package logic;

/**
 * Placeholder Score class
 * Stores player name, score, and config string (e.g. board size, mode, etc.)
 */
public class Score {
    private String name;
    private int score;
    private String config;

    // TODO: Add additional fields from JSON config if needed (fieldWidth, playerType, etc.)

    public Score(String name, int score, String config) {
        this.name = name;
        this.score = score;
        this.config = config;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public String getConfig() { return config; }
    public void setConfig(String config) { this.config = config; }

    @Override
    public String toString() {
        return name + " - " + score + " (" + config +")";
        // TODO: append other config info if needed
    }

    // Sample scores for testing
    public static Score[] sampleScores() {
        return new Score[] {
                new Score("Player1", 1200, "8*15(10) External Double"),
                new Score("Player2", 900, "10*20(2) AI Single"),
                new Score("Player3", 1500, "13*25(10) Human Single")
        };
    }
}
