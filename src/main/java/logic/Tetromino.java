package logic;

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

    public int[][] getRotatedBlocks() {
        rotation = (rotation + 1) % 4;
        int[][] rotated = getBlocks();
        rotation = (rotation + 3) % 4; // revert
        return rotated;
    }
}
