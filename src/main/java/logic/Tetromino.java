package logic;

/* Sample only */

public class Tetromino {
    // Enum for Tetromino types (optional)
    public enum Type {
        I, O, T, S, Z, J, L
    }

    private final Type type;

    // Constructor
    public Tetromino(Type type) {
        this.type = type;
    }

    // Get current type
    public Type getType() {
        return type;
    }

    // Rotate Tetromino (stub)
    public void rotate() {
        System.out.println("Rotate called (stub)");
    }

    // Get blocks positions (stub)
    public int[][] getBlocks() {
        // Return dummy shape data
        return new int[4][2]; // 4 blocks with (x,y)
    }
}
