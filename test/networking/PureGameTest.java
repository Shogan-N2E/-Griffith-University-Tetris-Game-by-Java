package networking;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class PureGameTest {

    @Test
    void testParameterizedConstructorAndGetters() {
        int[][] cells = {{0,1},{1,0}};
        int[][] current = {{1,1},{0,1}};
        int[][] next = {{0,1,0},{1,1,1}};

        PureGame game = new PureGame(2, 2, cells, current, next);

        assertEquals(2, game.getWidth());
        assertEquals(2, game.getHeight());
        assertArrayEquals(cells, game.getCells());
        assertArrayEquals(current, game.getCurrentShape());
        assertArrayEquals(next, game.getNextShape());
    }

    @Test
    void testSetters() {
        PureGame game = new PureGame();
        game.setWidth(10);
        game.setHeight(20);

        int[][] cells = new int[20][10];
        int[][] current = {{1,0},{1,1}};
        int[][] next = {{0,1,0},{1,1,1}};

        game.setCells(cells);
        game.setCurrentShape(current);
        game.setNextShape(next);

        assertEquals(10, game.getWidth());
        assertEquals(20, game.getHeight());
        assertSame(cells, game.getCells());
        assertSame(current, game.getCurrentShape());
        assertSame(next, game.getNextShape());
    }

    @Test
    void testCellsArrayIntegrity() {
        int[][] cells = {
                {0,0,1},
                {1,0,0},
                {0,1,1}
        };
        PureGame game = new PureGame(3, 3, cells, null, null);

        assertEquals(3, game.getCells().length);
        assertEquals(3, game.getCells()[0].length);
        assertArrayEquals(new int[]{0,0,1}, game.getCells()[0]);
    }

    @Test
    void testToStringContainsFields() {
        PureGame game = new PureGame(5, 10, new int[10][5], null, null);
        String str = game.toString();

        assertTrue(str.contains("width=5"));
        assertTrue(str.contains("height=10"));
        assertTrue(str.contains("cells="));
    }
}