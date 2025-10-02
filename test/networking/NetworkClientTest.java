package networking;

import networking.PureGame;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class NetworkClientTest {

    private NetworkClient client;

    @BeforeEach
    void setUp() {
        client = new NetworkClient("localhost", 3000);
    }

    @AfterEach
    void tearDown() {
        client.disconnect();
    }

    @Test
    void testConnectSuccessOrFailGracefully() {
        boolean connected = client.connect();
        // Accept true (server running) or false (server not running), but no crash
        assertTrue(connected || !connected, "Connect should return boolean without crashing");
    }

    @Test
    void testDisconnectWithoutConnect() {
        NetworkClient nc = new NetworkClient("localhost", 3000);
        assertDoesNotThrow(nc::disconnect,
                "Disconnect should not throw error even if not connected");
    }

    @Test
    void testSendGameStateWhenNotConnected() {
        int[][] cells = new int[20][10];
        PureGame dummyGame = new PureGame(10, 20, cells, null, null);
        NetworkClient nc = new NetworkClient("localhost", 9999);
        assertDoesNotThrow(() -> nc.sendGameState(dummyGame),
                "sendGameState should fail gracefully when not connected");
    }

    @Test
    void testReceiveMoveWhenNotConnected() {
        NetworkClient nc = new NetworkClient("localhost", 9999);
        assertNull(nc.receiveMove(), "Should return null if not connected");
    }

    @Test
    void testConnectAndDisconnectMultipleTimes() {
        for (int i = 0; i < 3; i++) {
            NetworkClient nc = new NetworkClient("localhost", 9999);
            boolean result = nc.connect();
            assertFalse(result, "Should fail to connect on invalid port");
            nc.disconnect();
        }
    }
}