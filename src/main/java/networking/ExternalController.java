package networking;

import logic.Game;
import javafx.application.Platform;
import javafx.scene.control.Alert;

public class ExternalController {

    private final Game game;
    private final NetworkClient client;
    private boolean connectionFailed = false;
    private Alert activeWarning = null;

    public ExternalController(Game game, String host, int port) {
        this.game = game;
        this.client = new NetworkClient(host, port);
        System.out.println("[ExternalController] Initialized with server " + host + ":" + port);
    }

    public OpMove handleInput(PureGame gameState) {
        try {
            if (!client.connect()) {
                if (!connectionFailed) {
                    connectionFailed = true;
                    System.err.println("[ExternalController] Connection failed. Server not running.");

                    Platform.runLater(() -> {
                        if (activeWarning == null) {
                            activeWarning = new Alert(Alert.AlertType.WARNING);
                            activeWarning.setTitle("Connection Lost");
                            activeWarning.setHeaderText("Tetris Server not running");
                            activeWarning.setContentText("External AI disabled until server reconnects.");
                            // We don’t reset connectionFailed here, only when restored
                            activeWarning.show();
                        }
                    });
                }
                return null;
            }

            // ✅ Connection restored
            if (connectionFailed) {
                connectionFailed = false;
                Platform.runLater(() -> {
                    if (activeWarning != null) {
                        activeWarning.close();   // auto-close instead of waiting for "OK"
                        activeWarning = null;
                    }
                });
            }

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
