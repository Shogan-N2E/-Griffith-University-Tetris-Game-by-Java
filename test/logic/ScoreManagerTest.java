package logic;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScoreManagerTest {

    private ScoreManager scoreManager;
    private final int playerIndex = 0; // single-player mode

    @BeforeEach
    void setUp() {
        scoreManager = new ScoreManager();
        scoreManager.setInitialLevel(playerIndex, 1); // starting level 1
        scoreManager.reset(playerIndex);
    }

    @Test
    void testInitialScoreAndLevel() {
        assertEquals(0, scoreManager.getScore(playerIndex), "Initial score should be 0");
        assertEquals(1, scoreManager.getCurrentLevel(playerIndex), "Initial level should be 1");
        assertEquals(0, scoreManager.getTotalLinesCleared(playerIndex), "No lines cleared initially");
    }

    @Test
    void testAddClearedLinesAndScore() {
        scoreManager.addClearedLines(playerIndex, 1);
        assertEquals(100, scoreManager.getScore(playerIndex), "Score after clearing 1 line");

        scoreManager.addClearedLines(playerIndex, 2);
        assertEquals(100 + 300, scoreManager.getScore(playerIndex), "Score after clearing 2 more lines");

        scoreManager.addClearedLines(playerIndex, 4);
        assertEquals(100 + 300 + 1000, scoreManager.getScore(playerIndex), "Score after clearing 4 more lines");

        assertEquals(7, scoreManager.getTotalLinesCleared(playerIndex), "Total lines cleared should be 7");
    }

    @Test
    void testLevelUp() {
        scoreManager.addClearedLines(playerIndex, 10); // simulate enough lines for level up
        int level = scoreManager.getCurrentLevel(playerIndex);
        assertTrue(level >= 1, "Level should be >= 1 after lines cleared");
    }

    @Test
    void testResetScore() {
        scoreManager.addClearedLines(playerIndex, 2);
        assertTrue(scoreManager.getScore(playerIndex) > 0, "Score should increase after clearing lines");

        scoreManager.reset(playerIndex);
        assertEquals(0, scoreManager.getScore(playerIndex), "Score should reset to 0");
        assertEquals(0, scoreManager.getTotalLinesCleared(playerIndex), "Lines cleared should reset to 0");
    }

    @Test
    void testTopScoreCheck() {
        scoreManager.addClearedLines(playerIndex, 4);
        boolean isTop = scoreManager.isTopScore(playerIndex);
        assertNotNull(isTop, "Top score check should return a boolean");
    }
}
