package logic;

import java.util.Random;

/**
 * Factory class to create Tetrominoes.
 * Demonstrates SRP (only responsible for creating Tetrominoes)
 * and Factory pattern.
 */
public class TetrominoFactory {

    private static final Random random = new Random();

    /**
     * Create a random Tetromino (simple random version).
     */
    public static Tetromino createRandomTetromino() {
        Tetromino.Type[] values = Tetromino.Type.values();
        return new Tetromino(values[random.nextInt(values.length)]);
    }

    /**
     * Optional: Bag system to ensure each type appears once before repeating.
     * Could be extended later (demonstrates OCP).
     */
}
