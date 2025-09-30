package logic;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

import config.GameConfig;

public class ScoreManager {
    private final int PLAYER_COUNT;
    private int[] score;
    private int[] initialLevel;
    private int[] totalLinesCleared;

    private final IntegerProperty[] scores;
    private final IntegerProperty[] linesCleared;
    private final IntegerProperty[] levels;

    private static List<Score> highScores = new ArrayList<>();
    private static final Path SCORE_DIR = Paths.get(""); // empty string = current working dir = root

    private static final Path SCORE_FILE = Path.of("Score.json");
    private static final Path TMP_FILE = Path.of("Score.json.tmp");


    private Runnable onScoresUpdated;

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public ScoreManager(int playerCount) {
        this.PLAYER_COUNT = playerCount;

        score = new int[PLAYER_COUNT];
        initialLevel = new int[PLAYER_COUNT];
        totalLinesCleared = new int[PLAYER_COUNT];

        scores = new IntegerProperty[PLAYER_COUNT];
        linesCleared = new IntegerProperty[PLAYER_COUNT];
        levels = new IntegerProperty[PLAYER_COUNT];

        int startLevel = GameConfig.getInstance().getInitialLevel();
        for (int i = 0; i < PLAYER_COUNT; i++) {
            scores[i] = new SimpleIntegerProperty(0);
            linesCleared[i] = new SimpleIntegerProperty(0);
            levels[i] = new SimpleIntegerProperty(startLevel);
            initialLevel[i] = startLevel;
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
        return switch (lines) {
            case 1 -> 100;
            case 2 -> 300;
            case 3 -> 600;
            case 4 -> 1000;
            default -> 0;
        };
    }

    public void reset(int playerIndex) {
        if (playerIndex < 0 || playerIndex >= PLAYER_COUNT) return;

        score[playerIndex] = 0;
        totalLinesCleared[playerIndex] = 0;
        scores[playerIndex].set(0);
        linesCleared[playerIndex].set(0);

        int startLevel = GameConfig.getInstance().getInitialLevel();
        initialLevel[playerIndex] = startLevel;
        levels[playerIndex].set(startLevel);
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
        notifyUpdate();
    }

    public void submitHighScore(int playerIndex, String playerName, Score.ScoreConfig config) {
        Score newScore = new Score(playerName, getScore(playerIndex), config);
        highScores.add(newScore);

        // Sort descending
        highScores.sort((a, b) -> Integer.compare(b.getScore(), a.getScore()));

        if (highScores.size() > 10) {
            highScores = new ArrayList<>(highScores.subList(0, 10));
        }

        saveHighScores();
        notifyUpdate();
    }

    private void notifyUpdate() {
        if (onScoresUpdated != null) {
            onScoresUpdated.run();
        }
    }

    // --- Persistence ---
    private void loadHighScores() {
        if (!Files.exists(SCORE_FILE)) return;

        try (Reader reader = Files.newBufferedReader(SCORE_FILE, StandardCharsets.UTF_8)) {
            Type type = new TypeToken<ScoreListWrapper>() {}.getType();
            ScoreListWrapper wrapper = gson.fromJson(reader, type);
            if (wrapper != null && wrapper.scores != null) {
                highScores = new ArrayList<>(wrapper.scores);
            }
        } catch (IOException e) {
            System.err.println("Failed to load high scores: " + e.getMessage());
        }
    }

    private void saveHighScores() {
        try {
            if (!Files.exists(SCORE_DIR)) {
                Files.createDirectories(SCORE_DIR);
            }

            ScoreListWrapper wrapper = new ScoreListWrapper();
            wrapper.scores = highScores;

            try (Writer writer = Files.newBufferedWriter(TMP_FILE, StandardCharsets.UTF_8)) {
                gson.toJson(wrapper, writer);
            }

            Files.move(TMP_FILE, SCORE_FILE,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);

        } catch (IOException e) {
            System.err.println("Failed to save high scores: " + e.getMessage());
        }
    }

    public void setOnScoresUpdated(Runnable listener) {
        this.onScoresUpdated = listener;
    }

    // Wrapper class for JSON format
    private static class ScoreListWrapper {
        List<Score> scores;
    }
}
