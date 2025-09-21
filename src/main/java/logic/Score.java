package logic;

public class Score {
    private String name;
    private int score;
    private ScoreConfig config;

    public Score(String name, int score, ScoreConfig config) {
        this.name = name;
        this.score = score;
        this.config = config;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public ScoreConfig getConfig() { return config; }
    public void setConfig(ScoreConfig config) { this.config = config; }

    @Override
    public String toString() {
        if (config != null) {
            return name + " - " + score + " (" + config.toString() + ")";
        } else {
            return name + " - " + score;
        }
    }

    // Sample scores for testing
    public static Score[] sampleScores() {
        return new Score[] {
                new Score("Player1", 1200, new ScoreConfig(8, 15, 10, 0, 1)),
                new Score("Player2", 900, new ScoreConfig(10, 20, 2, 1, 0)),
                new Score("Player3", 1500, new ScoreConfig(13, 25, 10, 0, 0))
        };
    }

    // Inner class for structured config
    public static class ScoreConfig {
        private int fieldWidth;
        private int fieldHeight;
        private int initLevel;
        private int playerType; // 0 = Human, 1 = AI, 2 = External
        private int playMode;   // 0 = Single, 1 = Double

        public ScoreConfig(int fieldWidth, int fieldHeight, int initLevel, int playerType, int playMode) {
            this.fieldWidth = fieldWidth;
            this.fieldHeight = fieldHeight;
            this.initLevel = initLevel;
            this.playerType = playerType;
            this.playMode = playMode;
        }

        public int getFieldWidth() { return fieldWidth; }
        public void setFieldWidth(int fieldWidth) { this.fieldWidth = fieldWidth; }

        public int getFieldHeight() { return fieldHeight; }
        public void setFieldHeight(int fieldHeight) { this.fieldHeight = fieldHeight; }

        public int getInitLevel() { return initLevel; }
        public void setInitLevel(int initLevel) { this.initLevel = initLevel; }

        public int getPlayerType() { return playerType; }
        public void setPlayerType(int playerType) { this.playerType = playerType; }

        public int getPlayMode() { return playMode; }
        public void setPlayMode(int playMode) { this.playMode = playMode; }

        @Override
        public String toString() {
            String typeStr = switch (playerType) {
                case 0 -> "Human";
                case 1 -> "AI";
                case 2 -> "External";
                default -> "Unknown";
            };
            String modeStr = switch (playMode) {
                case 0 -> "Single";
                case 1 -> "Double";
                default -> "Unknown";
            };
            return fieldWidth + "x" + fieldHeight + " (L" + initLevel + ") " + typeStr + " " + modeStr;
        }
    }
}
