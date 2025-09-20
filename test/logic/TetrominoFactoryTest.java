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

    @Test
    void testCreateRandomTetrominoReturnsNewInstances() {
        Tetromino t1 = TetrominoFactory.createRandomTetromino();
        Tetromino t2 = TetrominoFactory.createRandomTetromino();
        assertNotSame(t1, t2, "Factory should create new Tetromino instances, not reuse the same one");
    }

    @Test
    void testFactoryCanProduceAllTetrominoTypes() {
        boolean[] seen = new boolean[Tetromino.Type.values().length];

        for (int i = 0; i < 1000; i++) { // large sample to increase coverage
            Tetromino t = TetrominoFactory.createRandomTetromino();
            seen[t.getType().ordinal()] = true;
        }

        for (int i = 0; i < seen.length; i++) {
            assertTrue(seen[i], "Factory should eventually produce type: " + Tetromino.Type.values()[i]);
        }
    }
}
