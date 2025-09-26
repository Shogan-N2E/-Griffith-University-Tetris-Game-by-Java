package networking;

import logic.Game;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

public class ExternalController {

    private final Game game;
    private final NetworkClient client;
    private boolean connectionFailed = false;

    public ExternalController(Game game, String host, int port) {
        this.game = game;
        this.client = new NetworkClient(host, port);
        System.out.println("[ExternalController] Initialized with server " + host + ":" + port);
    }

    /**
     * Sends the current game state to the server and receives the computed optimal move.
     * This method does NOT apply the move to the game; ExternalAIController handles that.
     */
    public OpMove handleInput(PureGame gameState) {
        try {
            System.out.println("[ExternalController] Attempting to connect to server...");
            if (!client.connect()) {
                if (!connectionFailed) {
                    connectionFailed = true;
                    System.err.println("[ExternalController] Connection failed. Server not running.");
                    showDisconnectedWarning();
                }
                return null;
            }

            // reset flag if reconnect succeeds
            if (connectionFailed) {
                connectionFailed = false;
                System.out.println("[ExternalController] Reconnected to server.");
            }

            System.out.println("[ExternalController] Connected to server. Sending game state...");
            client.sendGameState(gameState);

            OpMove move = client.receiveMove();

            if (move != null) {
                System.out.println("[ExternalController] Received move from server: " + move);
            } else {
                System.err.println("[ExternalController] No move received from server.");
            }

            return move;

        } catch (Exception e) {
            System.err.println("[ExternalController] Error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /** Show a non-blocking JavaFX warning dialog */
    private void showDisconnectedWarning() {
        Platform.runLater(() -> {
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Server Disconnected");
            alert.setHeaderText(null);
            alert.setContentText("Tetris Server not running. External AI disabled.");
            alert.show(); // non-blocking, no freeze
        });
    }
}
