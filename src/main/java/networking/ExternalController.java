package networking;

import javafx.application.Platform;
import javax.swing.JOptionPane;
import logic.Game;

public class ExternalController {

    private final Game game;
    private final NetworkClient client;
    private boolean connectionFailed = false;

    public ExternalController(Game game, String host, int port) {
        this.game = game;
        this.client = new NetworkClient(host, port);
    }

    public OpMove handleInput(PureGame gameState) {
        try {
            if (!client.connect()) {
                if (!connectionFailed) {
                    connectionFailed = true;
                    Platform.runLater(() ->
                            JOptionPane.showMessageDialog(null,
                                    "Tetris Server not running. External control disabled."));
                }
                return null;
            }

            client.sendGameState(gameState);
            OpMove move = client.receiveMove();

            if (move != null) {
                System.out.println("Received move from server: " + move);

                Platform.runLater(() -> {
                    for (int i = 0; i < move.getOpRotate(); i++)
                        game.rotateTetromino();

                    int deltaX = move.getOpX() - game.getPieceCol();
                    if (deltaX > 0)
                        for (int i = 0; i < deltaX; i++) game.moveTetrominoRight();
                    else
                        for (int i = 0; i < -deltaX; i++) game.moveTetrominoLeft();

                    game.moveTetrominoDown();
                });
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
