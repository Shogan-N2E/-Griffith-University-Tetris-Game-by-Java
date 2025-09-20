package logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TetrominoFactoryTest {

    @Test
    void testCreateRandomTetrominoNotNull() {
        Tetromino tetromino = TetrominoFactory.createRandomTetromino();
        assertNotNull(tetromino, "Factory should never return null");
    }

    @Test
    void testCreateRandomTetrominoValidType() {
        Tetromino tetromino = TetrominoFactory.createRandomTetromino();
        assertNotNull(tetromino.getType(), "Tetromino type should not be null");
        assertTrue(tetromino.getType() instanceof Tetromino.Type, "Type should be one of Tetromino.Type");
    }

    @Test
    void testRandomnessProducesDifferentTypes() {
        boolean[] seen = new boolean[Tetromino.Type.values().length];

        for (int i = 0; i < 100; i++) {
            Tetromino t = TetrominoFactory.createRandomTetromino();
            seen[t.getType().ordinal()] = true;
        }

        long uniqueCount = java.util.stream.IntStream.range(0, seen.length)
                .filter(i -> seen[i])
                .count();

        assertTrue(uniqueCount > 1, "Factory should produce more than one unique Tetromino type after many calls");
    }
}
