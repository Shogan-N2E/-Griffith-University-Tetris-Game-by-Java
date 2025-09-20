package logic;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ScoreManager {
    private int[] score;
    private int[] initialLevel;
    private int[] totalLinesCleared;

    private static final int PLAYER_COUNT = 1;

    private final IntegerProperty[] scores = new IntegerProperty[PLAYER_COUNT];
    private final IntegerProperty[] linesCleared = new IntegerProperty[PLAYER_COUNT];
    private final IntegerProperty[] levels = new IntegerProperty[PLAYER_COUNT];

    private static List<Score> highScores = new ArrayList<>();

    private Runnable onScoresUpdated;

    public ScoreManager() {
        score = new int[PLAYER_COUNT];
        initialLevel = new int[PLAYER_COUNT];
        totalLinesCleared = new int[PLAYER_COUNT];

        for (int i = 0; i < PLAYER_COUNT; i++) {
            scores[i] = new SimpleIntegerProperty(0);
            linesCleared[i] = new SimpleIntegerProperty(0);
            levels[i] = new SimpleIntegerProperty(0);
        }

        loadHighScores();
    }

    // --- Score update methods ---

    public void addClearedLines(int playerIndex, int lines) {
        if (playerIndex < 0 || playerIndex >= PLAYER_COUNT) return;

        totalLinesCleared[playerIndex] += lines;
        linesCleared[playerIndex].set(totalLinesCleared[playerIndex]);

        int pointsEarned = calculateScore(lines, playerIndex);
        score[playerIndex] += pointsEarned;
        scores[playerIndex].set(score[playerIndex]);

        levels[playerIndex].set(initialLevel[playerIndex] + totalLinesCleared[playerIndex] / 10);
    }

    public void addScore(int playerIndex, int points) {
        if (playerIndex < 0 || playerIndex >= PLAYER_COUNT) return;

        score[playerIndex] += points;
        scores[playerIndex].set(score[playerIndex]);
    }

    private int calculateScore(int lines, int playerIndex) {
        int baseScore = switch (lines) {
            case 1 -> 100;
            case 2 -> 300;
            case 3 -> 600;
            case 4 -> 1000;
            default -> 0;
        };
        return baseScore;
    }

    public void reset(int playerIndex) {
        if (playerIndex < 0 || playerIndex >= PLAYER_COUNT) return;

        score[playerIndex] = 0;
        totalLinesCleared[playerIndex] = 0;
        scores[playerIndex].set(0);
        linesCleared[playerIndex].set(0);
        levels[playerIndex].set(initialLevel[playerIndex]);
    }

    // --- Getters ---

    public IntegerProperty scoreProperty(int playerIndex) { return scores[playerIndex]; }
    public IntegerProperty linesClearedProperty(int playerIndex) { return linesCleared[playerIndex]; }
    public IntegerProperty levelProperty(int playerIndex) { return levels[playerIndex]; }

    public int getScore(int playerIndex) { return score[playerIndex]; }
    public int getTotalLinesCleared(int playerIndex) { return totalLinesCleared[playerIndex]; }
    public int getCurrentLevel(int playerIndex) { return levels[playerIndex].get(); }
    public int getInitialLevel(int playerIndex) { return initialLevel[playerIndex]; }

    public void setInitialLevel(int playerIndex, int level) {
        if (playerIndex < 0 || playerIndex >= PLAYER_COUNT) return;
        initialLevel[playerIndex] = level;
        levels[playerIndex].set(level);
    }

    // --- High Score Management ---

    public boolean isTopScore(int playerIndex) {
        int currentScore = getScore(playerIndex);
        if (highScores.size() < 10) return true;
        return currentScore > highScores.get(highScores.size() - 1).getScore();
    }

    public List<Score> getHighScores() {
        return new ArrayList<>(highScores);
    }

    public void clearHighScores() {
        highScores.clear();
        saveHighScores();
    }

    private void loadHighScores() {
        // Placeholder: could load from file/db
        if (highScores.isEmpty()) {
            // Empty list initially
        }
    }

    private void saveHighScores() {
        // Placeholder for persistence
        System.out.println("High scores saved: " + highScores.size());
    }

    public void setOnScoresUpdated(Runnable listener) {
        this.onScoresUpdated = listener;
    }

    public void submitHighScore(int playerIndex, String playerName, String config) {
        Score newScore = new Score(playerName, getScore(playerIndex), config);
        highScores.add(newScore);

        highScores.sort((a, b) -> Integer.compare(b.getScore(), a.getScore()));
        if (highScores.size() > 10) {
            highScores = new ArrayList<>(highScores.subList(0, 10));
        }

        saveHighScores();

        // Notify UI if hooked
        if (onScoresUpdated != null) {
            onScoresUpdated.run();
        }
    }
}
