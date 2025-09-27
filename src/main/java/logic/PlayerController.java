package logic;

/**
 * Abstract base class for all player controllers (Human, AI, Network).
 * - Game calls makeMove() once per tick.
 * - Game calls onNewPiece() when a new piece is spawned.
 *
 * Subclasses should implement makeMove(). Override onNewPiece() if needed.
 */
public abstract class PlayerController {

    protected final Game game;
    protected final int playerIndex;

    /**
     * @param game the Game instance this controller manipulates
     * @param playerIndex index identifying which player this controller belongs to (0, 1, ...)
     */
    protected PlayerController(Game game, int playerIndex) {
        this.game = game;
        this.playerIndex = playerIndex;
    }

    /** Called each tick by Game (timeline). Human controllers may leave this empty. */
    public abstract void makeMove();

    /** Called by Game when a new piece is spawned. Optional for subclasses to override. */
    public void onNewPiece() { /* no-op by default */ }

    /** Helper getters */
    public int getPlayerIndex() { return playerIndex; }
    public Game getGame() { return game; }
}
