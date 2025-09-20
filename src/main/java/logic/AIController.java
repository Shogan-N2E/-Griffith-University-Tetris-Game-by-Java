package logic;

import java.util.Random;

public class AIController {

    private Game game;
    private Random random;

    public AIController(Game game) {
        this.game = game;
        this.random = new Random();
    }

    public void makeMove() {
        System.out.println("AI making a random move...");

        // Do nothing if game is over or paused
        if (game.isGameOver() || game.isPaused()) {
            return;
        }

        // Make a random decision
        int decision = random.nextInt(4);

        switch (decision) {
            case 0:
                game.moveTetrominoLeft();
                break;
            case 1:
                game.moveTetrominoRight();
                break;
            case 2:
                game.rotateTetromino();
                break;
            case 3:
                // Do nothing (let piece fall naturally)
                break;
        }
    }
}