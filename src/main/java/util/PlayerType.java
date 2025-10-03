package util;

/**
 * Defines the possible types of players in the game.
 * - HUMAN: controlled by a local user
 * - AI: computer-controlled player
 * - EXTERNAL: controlled via network (e.g., external client/server)
 */

// PlayerType.java
public enum PlayerType {
    Human,  // Controlled by keyboard
    AI,     // Controlled by the AI logic
    External; // Controlled via the network server (TetrisServer.jar)

    // You can add a toString() method for better display if needed
    @Override
    public String toString() {
        switch (this) {
            case Human: return "Human";
            case AI: return "AI";
            case External: return "External";
            default: throw new IllegalArgumentException();
        }
    }
}
