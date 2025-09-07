package logic;

import logic.Score;
import java.util.ArrayList;
import java.util.List;

/**
 * ScoreManager handles scoring and line clearing for multiple players.
 * Supports 2-player mode (can be extended).
 * Scoring rules:
 * 1 line: 100, 2 lines: 300, 3 lines: 600, 4 lines: 1000
 */
public class ScoreManager {

    private static final int PLAYER_COUNT = 2;
    private final int[] scores = new int[PLAYER_COUNT];
    private final int[] linesCleared = new int[PLAYER_COUNT];

    /** --- Add cleared lines for a player --- */
    public void addClearedLines(int playerIndex, int lines) {
        if (playerIndex < 0 || playerIndex >= PLAYER_COUNT) return;

        linesCleared[playerIndex] += lines;
        scores[playerIndex] += calculateScore(lines);
    }

    /** --- Calculate score based on lines cleared at once --- */
    private int calculateScore(int lines) {
        return switch (lines) {
            case 1 -> 100;
            case 2 -> 300;
            case 3 -> 600;
            case 4 -> 1000;
            default -> 0;
        };
    }

    /** --- Reset score for all players --- */
    public void reset() {
        for (int i = 0; i < PLAYER_COUNT; i++) {
            scores[i] = 0;
            linesCleared[i] = 0;
        }
    }

    /** --- Getters --- */
    public int getScore(int playerIndex) {
        if (playerIndex < 0 || playerIndex >= PLAYER_COUNT) return 0;
        return scores[playerIndex];
    }

    public int getLinesCleared(int playerIndex) {
        if (playerIndex < 0 || playerIndex >= PLAYER_COUNT) return 0;
        return linesCleared[playerIndex];
    }

    // --- New: return high scores (stub for now) ---
    public List<Score> getHighScores() {
        List<Score> list = new ArrayList<>();
        list.add(new Score("Tom", 869613, "8*15(10) External Double"));
        list.add(new Score("Anna", 754231, "8*15(10) AI Double"));
        list.add(new Score("Jerry", 623157, "10*20(2) AI Single"));
        list.add(new Score("Steven", 413218, "13*25(10) Human Single"));
        return list;
    }
}
