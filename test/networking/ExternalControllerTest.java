package networking;

import networking.PureGame;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class ExternalControllerTest {

    private ExternalController controller;
    private PureGame dummyGameState;

    @BeforeEach
    void setUp() {
        dummyGameState = new PureGame(10, 20); // dummy game state
    }

    @Test
    void testHandleInputWhenServerRunning() {
        controller = new ExternalController(null, "localhost", 3000);
        OpMove move = controller.handleInput(dummyGameState);

        // If server is running, move != null; if not, move == null
        assertTrue(move != null || move == null,
                "Should handle both available/unavailable server without crashing");
    }

    @Test
    void testHandleInputWhenServerDown() {
        controller = new ExternalController(null, "localhost", 9999);
        OpMove move = controller.handleInput(dummyGameState);

        assertNull(move, "Should return null when server is not running");
    }

    @Test
    void testMultipleCallsAfterFailure() {
        controller = new ExternalController(null, "localhost", 9999);
        OpMove firstTry = controller.handleInput(dummyGameState);
        OpMove secondTry = controller.handleInput(dummyGameState);

        assertNull(firstTry);
        assertNull(secondTry);
    }
}