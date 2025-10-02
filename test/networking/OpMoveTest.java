package networking;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class OpMoveTest {

    @Test
    void testDefaultConstructorAndSetters() {
        OpMove move = new OpMove();
        move.setOpX(5);
        move.setOpRotate(2);

        assertEquals(5, move.getOpX(), "opX should be set to 5");
        assertEquals(2, move.getOpRotate(), "opRotate should be set to 2");
    }

    @Test
    void testParameterizedConstructor() {
        OpMove move = new OpMove(7, 3);
        assertEquals(7, move.getOpX(), "opX should be initialized via constructor");
        assertEquals(3, move.getOpRotate(), "opRotate should be initialized via constructor");
    }

    @Test
    void testToStringContainsFields() {
        OpMove move = new OpMove(1, 4);
        String result = move.toString();
        assertTrue(result.contains("opX=1"), "toString should contain opX value");
        assertTrue(result.contains("opRotate=4"), "toString should contain opRotate value");
    }

    @Test
    void testUpdateValues() {
        OpMove move = new OpMove(0, 0);
        move.setOpX(10);
        move.setOpRotate(5);

        assertEquals(10, move.getOpX());
        assertEquals(5, move.getOpRotate());
    }
}