package networking;

import javafx.application.Platform;
import javax.swing.JOptionPane;

/**
 * ExternalController
 * Sends PureGame to the server and receives OpMove from the server.
 * If the server is down, shows a popup alert.
 */
public class ExternalController {

    private final NetworkClient client;

    public ExternalController(NetworkClient client) {
        this.client = client;
    }

    /**
     * Handle external player input
     * @param gameState current game state (PureGame)
     * @return optimal move (OpMove) received from the server, null if failed
     */
    public OpMove handleInput(PureGame gameState) {
        try {
            // Try to connect if not already connected
            if (!client.connect()) {
                Platform.runLater(() ->
                        JOptionPane.showMessageDialog(null,
                                "Tetris Server not running. External control disabled.")
                );
                return null;
            }

            // Send the current game state
            client.sendGameState(gameState);

            // Receive server response
            OpMove move = client.receiveMove();

            if (move != null) {
                System.out.println("Received move from server: " + move);
                // TODO: Apply move to GameBoard
            } else {
                System.err.println("No move received from server.");
            }

            return move;
        } catch (Exception e) {
            System.err.println("Error in ExternalController: " + e.getMessage());
            return null;
        }
    }
}