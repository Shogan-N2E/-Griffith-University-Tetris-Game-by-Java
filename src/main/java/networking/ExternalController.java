package networking;

import logic.Game;
import javafx.application.Platform;
import javax.swing.JOptionPane;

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
                    Platform.runLater(() ->
                            JOptionPane.showMessageDialog(null,
                                    "Tetris Server not running. External control disabled."));
                }
                return null;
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
}
