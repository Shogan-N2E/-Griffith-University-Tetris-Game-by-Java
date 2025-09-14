package logic;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

import java.util.ArrayList;
import java.util.List;

public class ScoreManager {

    private static final int PLAYER_COUNT = 2;

    // Observable properties for each player
    private final IntegerProperty[] scores = new IntegerProperty[PLAYER_COUNT];
    private final IntegerProperty[] linesCleared = new IntegerProperty[PLAYER_COUNT];
    private final IntegerProperty[] levels = new IntegerProperty[PLAYER_COUNT];

    private final int initialLevel = 1;

    // High scores list
    private List<Score> highScores = new ArrayList<>();

    public ScoreManager() {
        for (int i = 0; i < PLAYER_COUNT; i++) {
            scores[i] = new SimpleIntegerProperty(0);
            linesCleared[i] = new SimpleIntegerProperty(0);
            levels[i] = new SimpleIntegerProperty(initialLevel);
        }
        // Optional: add some dummy high scores
        highScores.add(new Score("Tom", 869613, "8*15(10) External Double"));
        highScores.add(new Score("Anna", 754231, "8*15(10) AI Double"));
        highScores.add(new Score("Jerry", 623157, "10*20(2) AI Single"));
        highScores.add(new Score("Steven", 413218, "13*25(10) Human Single"));
    }

    /** --- Add cleared lines for a player --- */
    public void addClearedLines(int playerIndex, int lines) {
        if (playerIndex < 0 || playerIndex >= PLAYER_COUNT) return;

        linesCleared[playerIndex].set(linesCleared[playerIndex].get() + lines);
        scores[playerIndex].set(scores[playerIndex].get() + calculateScore(lines));

        // Update level automatically: level up every 10 lines
        levels[playerIndex].set(initialLevel + linesCleared[playerIndex].get() / 10);
    }

    private int calculateScore(int lines) {
        return switch (lines) {
            case 1 -> 100;
            case 2 -> 300;
            case 3 -> 600;
            case 4 -> 1000;
            default -> 0;
        };
    }

    /** --- Reset player --- */
    public void reset(int playerIndex) {
        if (playerIndex < 0 || playerIndex >= PLAYER_COUNT) return;
        scores[playerIndex].set(0);
        linesCleared[playerIndex].set(0);
        levels[playerIndex].set(initialLevel);
    }

    /** --- Getters for properties --- */
    public IntegerProperty scoreProperty(int playerIndex) { return scores[playerIndex]; }
    public IntegerProperty linesClearedProperty(int playerIndex) { return linesCleared[playerIndex]; }
    public IntegerProperty levelProperty(int playerIndex) { return levels[playerIndex]; }

    public int getScore(int playerIndex) { return scores[playerIndex].get(); }
    public int getLinesCleared(int playerIndex) { return linesCleared[playerIndex].get(); }
    public int getLevel(int playerIndex) { return levels[playerIndex].get(); }

    /** --- Check if the current score is in top 10 --- */
    public boolean isTopScore(int playerIndex) {
        int currentScore = getScore(playerIndex);
        // Assuming highScores is a sorted list of top scores
        if (highScores.size() < 10) return true; // automatically top 10 if less than 10 scores
        return currentScore > highScores.get(highScores.size() - 1).getScore();
    }

    /** --- High score management --- */
    public List<Score> getHighScores() {
        return new ArrayList<>(highScores);
    }

    public boolean isHighScore(int score) {
        if (highScores.size() < 10) return true;
        return score > highScores.get(highScores.size() - 1).getScore();
    }

    public void submitHighScore(int playerIndex, String playerName, String config) {
        int playerScore = getScore(playerIndex);
        highScores.add(new Score(playerName, playerScore, config));

        // Sort descending by score
        highScores.sort((a, b) -> Integer.compare(b.getScore(), a.getScore()));

        // Keep only top 10 scores
        if (highScores.size() > 10) {
            highScores = new ArrayList<>(highScores.subList(0, 10));
        }
    }

    /** --- Optional: set initial level externally --- */
    public void setInitialLevel(int playerIndex, int level) {
        if (playerIndex < 0 || playerIndex >= PLAYER_COUNT) return;
        levels[playerIndex].set(level);
    }
}
