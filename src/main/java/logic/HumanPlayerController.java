package logic;

import javafx.scene.input.KeyEvent;
import ui.GameBoard;
import config.GameConfig;
import audio.AudioManager;

public class HumanPlayerController extends PlayerController {

    private final GameBoard gameBoard;

    public HumanPlayerController(Game game, GameBoard gameBoard, int playerIndex) {
        super(game, playerIndex);
        this.gameBoard = gameBoard;
    }

    public void handleKeyPress(KeyEvent event) {
        if (event.isConsumed()) return;

        boolean handled = false;

        // Player 0 keys
        if (playerIndex == 0) {
            switch (event.getCode()) {
                case A -> { game.moveTetrominoLeft(0); handled = true; }
                case D -> { game.moveTetrominoRight(0); handled = true; }
                case W -> { game.rotateTetromino(0); handled = true; }
                case SPACE -> { game.moveTetrominoDown(0); handled = true; }
            }
        }

        // Player 1 keys if extended mode
        if (playerIndex == 1 && GameConfig.getInstance().isExtendMode()) {
            switch (event.getCode()) {
                case LEFT -> { game.moveTetrominoLeft(1); handled = true; }
                case RIGHT -> { game.moveTetrominoRight(1); handled = true; }
                case UP -> { game.rotateTetromino(1); handled = true; }
                case DOWN -> { game.moveTetrominoDown(1); handled = true; }
            }
        }

        // Shared keys
        AudioManager audio = AudioManager.getInstance();
        switch (event.getCode()) {
            case P -> {
                game.togglePause(playerIndex);
                if (gameBoard.getPauseOverlay() != null)
                    gameBoard.getPauseOverlay().setVisible(game.isPaused(playerIndex));
                handled = true;
            }
            case M -> {
                audio.toggleMusic();
                handled = true;
            }
            case S -> {
                audio.toggleSound();
                handled = true;
            }
        }

        if (handled) event.consume();
    }

    @Override
    public void makeMove() {
        // do nothing for human player
    }
}
