package networking;

import java.util.Arrays;

/**
 * Game state data model (DTO) for network transmission.
 * Holds board, active piece, and next piece from Game.java to send to the server.
 */
public class PureGame {
    private int width;
    private int height;
    private int[][] cells;          // Board state (0 = empty, 1 = filled)
    private String currentShape;    // Current Tetromino type (e.g., "I", "O", "T")
    private String nextShape;       // Next Tetromino type

    public PureGame() {}

    public PureGame(int width, int height, int[][] cells, String currentShape, String nextShape) {
        this.width = width;
        this.height = height;
        this.cells = cells;
        this.currentShape = currentShape;
        this.nextShape = nextShape;
    }

    // Getters/Setters
    public int getWidth() { return width; }
    public void setWidth(int width) { this.width = width; }

    public int getHeight() { return height; }
    public void setHeight(int height) { this.height = height; }

    public int[][] getCells() { return cells; }
    public void setCells(int[][] cells) { this.cells = cells; }

    public String getCurrentShape() { return currentShape; }
    public void setCurrentShape(String currentShape) { this.currentShape = currentShape; }

    public String getNextShape() { return nextShape; }
    public void setNextShape(String nextShape) { this.nextShape = nextShape; }

    @Override
    public String toString() {
        return "PureGame{" +
                "width=" + width +
                ", height=" + height +
                ", cells=" + Arrays.deepToString(cells) +
                ", currentShape='" + currentShape + '\'' +
                ", nextShape='" + nextShape + '\'' +
                '}';
    }
}