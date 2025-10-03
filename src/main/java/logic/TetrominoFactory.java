package logic;

import java.util.Random;

public class TetrominoFactory {

    private static final Random random = new Random();

    /**
     * Create a random Tetromino (simple random version).
     */
    public static Tetromino createRandomTetromino() {
        Tetromino.Type[] values = Tetromino.Type.values();
        return new Tetromino(values[random.nextInt(values.length)]);
    }

}
