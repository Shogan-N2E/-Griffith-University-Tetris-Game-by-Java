package advanced;

import logic.ScoreManager;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Demonstrates JUnit Parameterized Tests.
 * Tests the score calculation rules in ScoreManager with multiple input values.
 */
public class ScoreManagerParamTest {

    @ParameterizedTest
    @CsvSource({
            "1, 100",
            "2, 300",
            "3, 600",
            "4, 1000"
    })
    void testCalculateScore(int lines, int expectedScore) {
        ScoreManager manager = new ScoreManager(1); // single player for testing
        manager.addClearedLines(0, lines);

        assertEquals(expectedScore, manager.getScore(0),
                "Score for clearing " + lines + " lines should be " + expectedScore);
    }
}