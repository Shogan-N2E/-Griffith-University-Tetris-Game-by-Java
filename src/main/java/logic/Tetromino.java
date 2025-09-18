package logic;

import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.paint.Color;

public class Tetromino {
    public enum Type {
        I, O, T, S, Z, J, L
    }

    private final Type type;
    private int rotation; // 0–3

    public Tetromino(Type type) {
        this.type = type;
        this.rotation = 0;
    }

    public Type getType() {
        return type;
    }

    // Rotate clockwise
    public void rotate() {
        rotation = (rotation + 1) % 4;
    }

    public int[][] getBlocks() {
        switch (type) {
            case I:
                if (rotation % 2 == 0) {
                    return new int[][] { { 0, 1 }, { 1, 1 }, { 2, 1 }, { 3, 1 } };
                } else {
                    return new int[][] { { 2, 0 }, { 2, 1 }, { 2, 2 }, { 2, 3 } };
                }
            case O:
                return new int[][] { { 1, 0 }, { 2, 0 }, { 1, 1 }, { 2, 1 } };
            case T:
                switch (rotation) {
                    case 0:
                        return new int[][] { { 1, 0 }, { 0, 1 }, { 1, 1 }, { 2, 1 } };
                    case 1:
                        return new int[][] { { 1, 0 }, { 1, 1 }, { 2, 1 }, { 1, 2 } };
                    case 2:
                        return new int[][] { { 0, 1 }, { 1, 1 }, { 2, 1 }, { 1, 2 } };
                    case 3:
                        return new int[][] { { 1, 0 }, { 0, 1 }, { 1, 1 }, { 1, 2 } };
                }
            case S:
                if (rotation % 2 == 0) {
                    return new int[][] { { 1, 0 }, { 2, 0 }, { 0, 1 }, { 1, 1 } };
                } else {
                    return new int[][] { { 1, 0 }, { 1, 1 }, { 2, 1 }, { 2, 2 } };
                }
            case Z:
                if (rotation % 2 == 0) {
                    return new int[][] { { 0, 0 }, { 1, 0 }, { 1, 1 }, { 2, 1 } };
                } else {
                    return new int[][] { { 2, 0 }, { 1, 1 }, { 2, 1 }, { 1, 2 } };
                }
            case J:
                switch (rotation) {
                    case 0:
                        return new int[][] { { 0, 0 }, { 0, 1 }, { 1, 1 }, { 2, 1 } };
                    case 1:
                        return new int[][] { { 1, 0 }, { 2, 0 }, { 1, 1 }, { 1, 2 } };
                    case 2:
                        return new int[][] { { 0, 1 }, { 1, 1 }, { 2, 1 }, { 2, 2 } };
                    case 3:
                        return new int[][] { { 1, 0 }, { 1, 1 }, { 0, 2 }, { 1, 2 } };
                }
            case L:
                switch (rotation) {
                    case 0:
                        return new int[][] { { 2, 0 }, { 0, 1 }, { 1, 1 }, { 2, 1 } };
                    case 1:
                        return new int[][] { { 1, 0 }, { 1, 1 }, { 1, 2 }, { 2, 2 } };
                    case 2:
                        return new int[][] { { 0, 1 }, { 1, 1 }, { 2, 1 }, { 0, 2 } };
                    case 3:
                        return new int[][] { { 0, 0 }, { 1, 0 }, { 1, 1 }, { 1, 2 } };
                }
        }
        throw new IllegalStateException("Invalid Tetromino type or rotation");
    }

    // Get blocks positions if rotated once (without modifying actual rotation)
    public int[][] getRotatedBlocks() {
        rotation = (rotation + 1) % 4;
        int[][] rotated = getBlocks();
        rotation = (rotation + 3) % 4; // revert
        return rotated;
    }

    /** --- Helper for ControlPanel next-block preview --- */
    public Rectangle[] getPreviewRectangles() {
        int[][] blocks = getBlocks();
        Rectangle[] preview = new Rectangle[blocks.length];
        Color color = getColorByType(type);
        for (int i = 0; i < blocks.length; i++) {
            Rectangle r = new Rectangle(10, 10, color); // javafx.scene.shape.Rectangle
            r.setStroke(Color.BLACK);
            r.setStrokeWidth(1);
            preview[i] = r;
        }
        return preview;
    }

    public Color getColor() {
        return switch(type) {
            case I -> Color.CYAN;
            case O -> Color.YELLOW;
            case T -> Color.PURPLE;
            case S -> Color.GREEN;
            case Z -> Color.RED;
            case J -> Color.BLUE;
            case L -> Color.ORANGE;
        };
    }

    // helper to assign color to each type
    private Color getColorByType(Type type) {
        return switch (type) {
            case I -> Color.CYAN;
            case O -> Color.YELLOW;
            case T -> Color.PURPLE;
            case S -> Color.GREEN;
            case Z -> Color.RED;
            case J -> Color.BLUE;
            case L -> Color.ORANGE;
        };
    }
}
