package logic;

import javafx.scene.input.KeyEvent;
import ui.GameBoard;
import config.GameConfig;

public class HumanPlayerController extends PlayerController {

    private final GameBoard gameBoard;

    public HumanPlayerController(Game game, GameBoard gameBoard, int playerIndex) {
        super(game, playerIndex);
        this.gameBoard = gameBoard;
    }

    public void handleKeyPress(KeyEvent event) {
        if (event.isConsumed()) return;

        boolean handled = false;

        // Player 0 movement/rotation
        if (playerIndex == 0) {
            switch (event.getCode()) {
                case A     -> { game.moveTetrominoLeft(0);  handled = true; }
                case D     -> { game.moveTetrominoRight(0); handled = true; }
                case W     -> { game.rotateTetromino(0);    handled = true; }
                case SPACE -> { game.moveTetrominoDown(0);  handled = true; }
            }
        }

        // Player 1 movement/rotation (only if extend mode)
        if (playerIndex == 1 && GameConfig.getInstance().isExtendMode()) {
            switch (event.getCode()) {
                case LEFT  -> { game.moveTetrominoLeft(1);  handled = true; }
                case RIGHT -> { game.moveTetrominoRight(1); handled = true; }
                case UP    -> { game.rotateTetromino(1);    handled = true; }
                case DOWN  -> { game.moveTetrominoDown(1);  handled = true; }
            }
        }

        if (handled) event.consume();
    }

    @Override
    public void makeMove() {
        // Human player: no automated move
    }
}
