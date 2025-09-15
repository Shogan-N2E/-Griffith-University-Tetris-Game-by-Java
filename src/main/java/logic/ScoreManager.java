package logic;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

import java.util.ArrayList;
import java.util.List;

public class ScoreManager {
    private int[] score;             // player's current score
    private int[] initialLevel;      // starting level from config
    private int[] totalLinesCleared; // total lines cleared for level calculation

    private static final int PLAYER_COUNT = 1; // single-player mode

    // Observable properties for each player
    private final IntegerProperty[] scores = new IntegerProperty[PLAYER_COUNT];
    private final IntegerProperty[] linesCleared = new IntegerProperty[PLAYER_COUNT];
    private final IntegerProperty[] levels = new IntegerProperty[PLAYER_COUNT];

    // High scores list
    private List<Score> highScores = new ArrayList<>();

    public ScoreManager() {
        // single-player mode
        score = new int[PLAYER_COUNT];
        initialLevel = new int[PLAYER_COUNT];
        totalLinesCleared = new int[PLAYER_COUNT];

        for (int i = 0; i < PLAYER_COUNT; i++) {
            scores[i] = new SimpleIntegerProperty(0);
            linesCleared[i] = new SimpleIntegerProperty(0);
            levels[i] = new SimpleIntegerProperty(0);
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

        totalLinesCleared[playerIndex] += lines;
        linesCleared[playerIndex].set(totalLinesCleared[playerIndex]);

        // Score update
        score[playerIndex] += calculateScore(lines);
        scores[playerIndex].set(score[playerIndex]);

        // Update level automatically: level up every 10 lines
        levels[playerIndex].set(initialLevel[playerIndex] + totalLinesCleared[playerIndex] / 10);
    }

    /** --- Add points directly to score --- */
    public void addScore(int playerIndex, int points) {
        if (playerIndex < 0 || playerIndex >= PLAYER_COUNT) return;

        score[playerIndex] += points;
        scores[playerIndex].set(score[playerIndex]);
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

        score[playerIndex] = 0;
        totalLinesCleared[playerIndex] = 0;
        linesCleared[playerIndex].set(0);
        scores[playerIndex].set(0);
        levels[playerIndex].set(initialLevel[playerIndex]);
    }

    /** --- Getters for properties (for binding) --- */
    public IntegerProperty scoreProperty(int playerIndex) { return scores[playerIndex]; }
    public IntegerProperty linesClearedProperty(int playerIndex) { return linesCleared[playerIndex]; }
    public IntegerProperty levelProperty(int playerIndex) { return levels[playerIndex]; }

    /** --- Direct value getters --- */
    public int getScore(int playerIndex) { return score[playerIndex]; }
    public int getTotalLinesCleared(int playerIndex) { return totalLinesCleared[playerIndex]; }
    public int getCurrentLevel(int playerIndex) { return levels[playerIndex].get(); }
    public int getInitialLevel(int playerIndex) { return initialLevel[playerIndex]; }

    /** --- High score management --- */
    public boolean isTopScore(int playerIndex) {
        int currentScore = getScore(playerIndex);
        if (highScores.size() < 10) return true;
        return currentScore > highScores.get(highScores.size() - 1).getScore();
    }

    public List<Score> getHighScores() {
        return new ArrayList<>(highScores);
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

    /** --- Set initial level externally --- */
    public void setInitialLevel(int playerIndex, int level) {
        if (playerIndex < 0 || playerIndex >= PLAYER_COUNT) return;
        initialLevel[playerIndex] = level;
        levels[playerIndex].set(level);
    }
}
