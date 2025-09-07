package ui;

import logic.Score;
import java.util.List;

public class ScoreDisplay {

    private List<Score> topScores;

    // Current scores and levels for Player 1 and Player 2
    private int playerOneScore;
    private int playerOneLevel;
    private int playerTwoScore;
    private int playerTwoLevel;

    public ScoreDisplay() {
        // TODO: initialize topScores with real data from Score objects
        playerOneScore = 0;
        playerOneLevel = 1;
        playerTwoScore = 0;
        playerTwoLevel = 1;
    }

    public void showTopScores() {
        System.out.println("Top Scores:");
        for (Score s : topScores) {
            System.out.println(s.getName() + " - " + s.getScore());
            // TODO: display other config info if needed
        }
    }

    public void showCurrentScores() {
        System.out.println("Player 1: " + playerOneScore + " (Level " + playerOneLevel + ")");
        System.out.println("Player 2: " + playerTwoScore + " (Level " + playerTwoLevel + ")");
    }

    public void updateDisplay() {
        // TODO: update topScores and current scores dynamically
        showTopScores();
        showCurrentScores();
    }

    public void clearTopScores() {
        topScores.clear();
    }

    // TODO: methods to set P1/P2 score and level externally
    public void setPlayerOneScore(int score) { this.playerOneScore = score; }
    public void setPlayerOneLevel(int level) { this.playerOneLevel = level; }
    public void setPlayerTwoScore(int score) { this.playerTwoScore = score; }
    public void setPlayerTwoLevel(int level) { this.playerTwoLevel = level; }
}
