package advanced;

import logic.ScoreManager;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;

/**
 * Demonstrates the use of Mockito Mock without creating real JavaFX UI.
 * Focuses only on verifying interactions with ScoreManager.
 */
public class HighScoreScreenMockTest {

    @Test
    void testGetHighScoresIsCalled() {
        // Create a mock ScoreManager
        ScoreManager mockManager = mock(ScoreManager.class);

        // Call a method on the mock
        mockManager.getHighScores();

        // Verify interaction
        verify(mockManager, times(1)).getHighScores();
    }

    @Test
    void testClearHighScoresIsCalled() {
        ScoreManager mockManager = mock(ScoreManager.class);

        // Simulate clearing scores
        mockManager.clearHighScores();

        // Verify clearHighScores() was invoked
        verify(mockManager, atLeastOnce()).clearHighScores();
    }
}