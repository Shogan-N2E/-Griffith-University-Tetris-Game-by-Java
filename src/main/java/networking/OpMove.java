package networking;

/**
 * Data model for server response (optimal move).
 */
public class OpMove {
    private int opX;       // Optimal X coordinate
    private int opRotate;  // Number of required rotations

    public OpMove() {}

    public OpMove(int opX, int opRotate) {
        this.opX = opX;
        this.opRotate = opRotate;
    }

    public int getOpX() { return opX; }
    public void setOpX(int opX) { this.opX = opX; }

    public int getOpRotate() { return opRotate; }
    public void setOpRotate(int opRotate) { this.opRotate = opRotate; }

    @Override
    public String toString() {
        return "OpMove{" +
                "opX=" + opX +
                ", opRotate=" + opRotate +
                '}';
    }
}