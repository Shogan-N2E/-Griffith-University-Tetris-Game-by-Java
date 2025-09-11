package util;

/**
 * Defines the possible types of players in the game.
 * - HUMAN: controlled by a local user
 * - AI: computer-controlled player
 * - EXTERNAL: controlled via network (e.g., external client/server)
 */

// PlayerType.java
public enum PlayerType {
    HUMAN,  // Controlled by keyboard
    AI,     // Controlled by the AI logic
    EXTERNAL; // Controlled via the network server (TetrisServer.jar)

    // You can add a toString() method for better display if needed
    @Override
    public String toString() {
        switch (this) {
            case HUMAN: return "Human";
            case AI: return "AI";
            case EXTERNAL: return "External";
            default: throw new IllegalArgumentException();
        }
    }
}
