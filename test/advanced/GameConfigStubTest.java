package advanced;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Advanced Testing - Example of using a Stub instead of the real GameConfig.
 * The real GameConfig is a Singleton and depends on file I/O (Config.json),
 * which makes it hard to test in isolation.
 *
 * This Stub removes file I/O and simply returns fixed values for testing.
 */
class GameConfigStub {
    public int getFieldWidth() {
        return 10; // fixed width
    }

    public int getFieldHeight() {
        return 20; // fixed height
    }

    public int getInitialLevel() {
        return 5; // pretend we always start at level 5
    }

    public boolean isMusicOn() {
        return true; // always true in this stub
    }

    public boolean isSoundOn() {
        return false; // always false in this stub
    }
}

public class GameConfigStubTest {

    @Test
    void testStubProvidesFixedValues() {
        GameConfigStub config = new GameConfigStub();

        assertEquals(10, config.getFieldWidth(), "Stub should return fixed width = 10");
        assertEquals(20, config.getFieldHeight(), "Stub should return fixed height = 20");
        assertEquals(5, config.getInitialLevel(), "Stub should return fixed level = 5");
        assertTrue(config.isMusicOn(), "Stub should return musicOn = true");
        assertFalse(config.isSoundOn(), "Stub should return soundOn = false");
    }
}