package logic;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

import ui.ControlPanel;
import ui.GameBoard;
import ui.ScoreDialog;
import audio.AudioManager;
import config.GameConfig;

public class Game {

    private final int numPlayers;
    private final String[] playerTypes;
    private final boolean[] isAIEnabled;
    private final AIPlayerController[] aiControllers;

    private final int[][][] boards;
    private final ScoreManager scoreManager;
    private final GameBoard[] gameBoards;
    private final ControlPanel[] controlPanels;

    private Tetromino[] activePieces;
    private Tetromino[] nextPieces;
    private int[] pieceRows;
    private int[] pieceCols;
    private boolean[] isPaused;
    private boolean[] isGameOver;
    private boolean[] scoreDialogShown;

    private Timeline[] timelines;
    private static final double BASE_SPEED = 500.0;
    private static final double SPEED_FACTOR = 0.8;
    private static final double MIN_SPEED = 150.0;
    private double[] currentSpeed;

    private final AudioManager audio = AudioManager.getInstance();
    private final GameConfig config;

    public Game(GameBoard[] gameBoards, ControlPanel[] controlPanels, GameConfig config, String[] playerTypes) {
        if (gameBoards.length != playerTypes.length || controlPanels.length != playerTypes.length) {
            throw new IllegalArgumentException("Must provide one GameBoard and ControlPanel per player");
        }

        this.numPlayers = playerTypes.length;
        this.gameBoards = gameBoards;
        this.controlPanels = controlPanels;
        this.config = config;
        this.playerTypes = playerTypes;
        this.isAIEnabled = new boolean[numPlayers];
        this.aiControllers = new AIPlayerController[numPlayers];

        this.scoreDialogShown = new boolean[numPlayers];
        for (int i = 0; i < numPlayers; i++) scoreDialogShown[i] = false;

        int rows = config.getFieldHeight();
        int cols = config.getFieldWidth();

        this.boards = new int[numPlayers][rows][cols];
        this.activePieces = new Tetromino[numPlayers];
        this.nextPieces = new Tetromino[numPlayers];
        this.pieceRows = new int[numPlayers];
        this.pieceCols = new int[numPlayers];
        this.isPaused = new boolean[numPlayers];
        this.isGameOver = new boolean[numPlayers];
        this.currentSpeed = new double[numPlayers];
        this.timelines = new Timeline[numPlayers];

        this.scoreManager = new ScoreManager(numPlayers);

        for (int i = 0; i < numPlayers; i++) {
            scoreManager.setInitialLevel(i, config.getInitialLevel());
            resetBoard(i);

            if ("AI".equals(playerTypes[i])) {
                isAIEnabled[i] = true;
                aiControllers[i] = new AIPlayerController(this, i);
            } else if ("External".equals(playerTypes[i])) {
                isAIEnabled[i] = true;
                aiControllers[i] = new NetworkPlayerController(this, i, "localhost", 3000);
            } else {
                isAIEnabled[i] = false;
                aiControllers[i] = null;
            }

            this.gameBoards[i].setGame(this);

            if (this.controlPanels[i] != null) {
                this.controlPanels[i].bindScoreManager(scoreManager, i);
                this.controlPanels[i].setPlayerType(playerTypes[i]);
                this.controlPanels[i].setInitialLevel(config.getInitialLevel());
            }
        }
    }

    private boolean[][] convertIntToBoolBoard(int[][] intBoard) {
        boolean[][] boolBoard = new boolean[intBoard.length][intBoard[0].length];
        for (int r = 0; r < intBoard.length; r++)
            for (int c = 0; c < intBoard[0].length; c++)
                boolBoard[r][c] = intBoard[r][c] != 0;
        return boolBoard;
    }

    public void start() {
        // Set sound effects on/off
        audio.setSound(config.isSoundOn());

        // Play background music only if enabled
        if (config.isMusicOn()) {
            audio.startMusic();
        } else {
            audio.stopMusic(); // just in case music was playing before
        }

        for (int i = 0; i < numPlayers; i++) {
            isGameOver[i] = false;
            isPaused[i] = false;
            resetBoard(i);
            scoreManager.reset(i);
            scoreManager.setInitialLevel(i, config.getInitialLevel());

            // --- Set initial speed according to initial level ---
            updateSpeed(i);

            nextPieces[i] = TetrominoFactory.createRandomTetromino();
            spawnPieceFromNext(i);

            if (aiControllers[i] != null)
                aiControllers[i].onNewPiece();

            final int playerIndex = i;
            timelines[i] = new Timeline(new KeyFrame(Duration.millis(currentSpeed[i]), e -> {
                if (!isPaused[playerIndex] && !isGameOver[playerIndex]) {
                    if (isAIEnabled[playerIndex] && aiControllers[playerIndex] != null)
                        aiControllers[playerIndex].makeMove();
                    moveTetrominoDown(playerIndex);
                }
            }));
            timelines[i].setCycleCount(Timeline.INDEFINITE);
            timelines[i].play();
        }
    }

    public void stopGame() {
        audio.stopMusic();
        for (Timeline t : timelines)
            if (t != null) t.stop();
    }

    // --- Movement, rotation, locking, clearing lines with sound ---
    public void moveTetrominoLeft(int playerIndex) {
        if (activePieces[playerIndex] == null || isPaused[playerIndex]) return;
        if (canMove(playerIndex, pieceRows[playerIndex], pieceCols[playerIndex] - 1)) pieceCols[playerIndex]--;
        gameBoards[playerIndex].drawTetromino(activePieces[playerIndex], pieceRows[playerIndex], pieceCols[playerIndex]);
        if (audio.isSoundOn()) audio.playMove();
    }

    public void moveTetrominoRight(int playerIndex) {
        if (activePieces[playerIndex] == null || isPaused[playerIndex]) return;
        if (canMove(playerIndex, pieceRows[playerIndex], pieceCols[playerIndex] + 1)) pieceCols[playerIndex]++;
        gameBoards[playerIndex].drawTetromino(activePieces[playerIndex], pieceRows[playerIndex], pieceCols[playerIndex]);
        if (audio.isSoundOn()) audio.playMove();
    }

    public void moveTetrominoDown(int playerIndex) {
        if (activePieces[playerIndex] == null || isPaused[playerIndex]) return;
        if (canMove(playerIndex, pieceRows[playerIndex] + 1, pieceCols[playerIndex])) pieceRows[playerIndex]++;
        else lockPiece(playerIndex);
        gameBoards[playerIndex].drawTetromino(activePieces[playerIndex], pieceRows[playerIndex], pieceCols[playerIndex]);
        if (audio.isSoundOn()) audio.playMove();
    }

    public void rotateTetromino(int playerIndex) {
        if (activePieces[playerIndex] == null || isPaused[playerIndex]) return;
        int[][] rotated = activePieces[playerIndex].getRotatedBlocks();
        boolean canRotate = true;
        for (int[] block : rotated) {
            int r = pieceRows[playerIndex] + block[1];
            int c = pieceCols[playerIndex] + block[0];
            if (r < 0 || r >= boards[playerIndex].length || c < 0 || c >= boards[playerIndex][0].length || boards[playerIndex][r][c] != 0) {
                canRotate = false;
                break;
            }
        }
        if (canRotate) {
            activePieces[playerIndex].rotate();
            if (audio.isSoundOn()) audio.playRotate();
        }
        gameBoards[playerIndex].drawTetromino(activePieces[playerIndex], pieceRows[playerIndex], pieceCols[playerIndex]);
    }

    private boolean canMove(int playerIndex, int targetRow, int targetCol) {
        Tetromino piece = activePieces[playerIndex];
        if (piece == null) return false;
        int[][] board = boards[playerIndex];
        for (int[] block : piece.getBlocks()) {
            int r = targetRow + block[1];
            int c = targetCol + block[0];
            if (r < 0 || r >= board.length || c < 0 || c >= board[0].length || board[r][c] != 0) return false;
        }
        return true;
    }

    private void lockPiece(int playerIndex) {
        Tetromino piece = activePieces[playerIndex];
        if (piece == null) return;
        for (int[] block : piece.getBlocks()) {
            int r = pieceRows[playerIndex] + block[1];
            int c = pieceCols[playerIndex] + block[0];
            boards[playerIndex][r][c] = 1;
        }
        activePieces[playerIndex] = null;
        if (audio.isSoundOn()) audio.playPiecePlaced();
        clearFullLines(playerIndex);
        spawnPieceFromNext(playerIndex);
    }

    private void clearFullLines(int playerIndex) {
        int rows = boards[playerIndex].length;
        int cols = boards[playerIndex][0].length;
        int clearedCount = 0;
        int[] clearedRows = new int[rows];

        for (int r = rows - 1; r >= 0; r--) {
            boolean full = true;
            for (int c = 0; c < cols; c++)
                if (boards[playerIndex][r][c] == 0) full = false;

            if (full) {
                clearedRows[clearedCount++] = r;
                for (int row = r; row > 0; row--)
                    System.arraycopy(boards[playerIndex][row - 1], 0, boards[playerIndex][row], 0, cols);
                for (int c = 0; c < cols; c++)
                    boards[playerIndex][0][c] = 0;
                r++;
            }
        }

        if (clearedCount > 0 && audio.isSoundOn()) audio.playLineClear();

        final boolean[][] boolBoard = convertIntToBoolBoard(boards[playerIndex]);
        final int finalClearedCount = clearedCount;

        if (clearedCount > 0) {
            gameBoards[playerIndex].flashClearedLines(clearedRows, clearedCount, () -> {
                scoreManager.addClearedLines(playerIndex, finalClearedCount);
                gameBoards[playerIndex].setBoard(boolBoard);
                updateSpeed(playerIndex);
            });
        } else {
            gameBoards[playerIndex].setBoard(boolBoard);
        }
    }

    private void spawnPieceFromNext(int playerIndex) {
        activePieces[playerIndex] = nextPieces[playerIndex];
        pieceRows[playerIndex] = 0;
        pieceCols[playerIndex] = boards[playerIndex][0].length / 2 - 1;
        nextPieces[playerIndex] = TetrominoFactory.createRandomTetromino();
        if (controlPanels[playerIndex] != null && nextPieces[playerIndex] != null)
            controlPanels[playerIndex].setNextBlock(nextPieces[playerIndex].getPreviewRectangles(), nextPieces[playerIndex].getBlocks());
        if (!canMove(playerIndex, pieceRows[playerIndex], pieceCols[playerIndex])) handleGameOver(playerIndex);
        if (aiControllers[playerIndex] != null) aiControllers[playerIndex].onNewPiece();
    }

    private void handleGameOver(int playerIndex) {
        isGameOver[playerIndex] = true;

        // Stop the game for this player
        if (timelines[playerIndex] != null) timelines[playerIndex].stop();

        // Play game over sound
        if (audio.isSoundOn()) audio.playGameOver();

        // Check top score
        int playerTypeCode = switch (playerTypes[playerIndex].toLowerCase()) {
            case "human" -> 0;
            case "ai" -> 1;
            case "external" -> 2;
            default -> 0;
        };
        if (!scoreDialogShown[playerIndex] && scoreManager.isTopScore(playerIndex)) {
            Score.ScoreConfig scoreConfig = new Score.ScoreConfig(
                    config.getFieldWidth(),
                    config.getFieldHeight(),
                    scoreManager.getInitialLevel(playerIndex),
                    playerTypeCode,
                    numPlayers == 1 ? 0 : 1
            );

            ScoreDialog dialog = new ScoreDialog(scoreManager, playerIndex, scoreConfig);
            dialog.showAndWait();
        }
    }

    private void resetBoard(int playerIndex) {
        int rows = boards[playerIndex].length;
        int cols = boards[playerIndex][0].length;
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                boards[playerIndex][r][c] = 0;
        activePieces[playerIndex] = null;
        nextPieces[playerIndex] = null;
    }

    private void updateSpeed(int playerIndex) {
        int level = scoreManager.getCurrentLevel(playerIndex);
        double newSpeed = BASE_SPEED * Math.pow(SPEED_FACTOR, level - 1);
        if (newSpeed < MIN_SPEED) newSpeed = MIN_SPEED;
        currentSpeed[playerIndex] = newSpeed;
        if (timelines[playerIndex] != null) timelines[playerIndex].setRate(BASE_SPEED / newSpeed);
    }
    // --- Getters for AIPlayerController, NetworkPlayerController, GameBoard ---
    public ScoreManager getScoreManager() { return scoreManager; }

    public Tetromino getActivePiece(int playerIndex) { return activePieces[playerIndex]; }

    public Tetromino getNextPiece(int playerIndex) { return nextPieces[playerIndex]; }

    public int getPieceRow(int playerIndex) { return pieceRows[playerIndex]; }

    public int getPieceCol(int playerIndex) { return pieceCols[playerIndex]; }

    public int[][] getBoard(int playerIndex) { return boards[playerIndex]; }

    public boolean isPaused(int playerIndex) { return isPaused[playerIndex]; }

    public boolean isGameOver(int playerIndex) { return isGameOver[playerIndex]; }

    public int getNumPlayers() { return numPlayers; }

    public String getPlayerType(int playerIndex) {
        if (playerIndex < 0 || playerIndex >= numPlayers) return null;
        return playerTypes[playerIndex];
    }

    public ControlPanel getControlPanel(int playerIndex) {
        if (playerIndex < 0 || playerIndex >= numPlayers) return null;
        return controlPanels[playerIndex];
    }

    // --- Utility methods used by GameBoard ---
    public void pauseGame(int playerIndex) {
        if (playerIndex < 0 || playerIndex >= numPlayers) return;
        if (isPaused[playerIndex] || isGameOver[playerIndex]) return;
        isPaused[playerIndex] = true;
        if (timelines[playerIndex] != null) timelines[playerIndex].pause();
    }

    public void resumeGame(int playerIndex) {
        if (playerIndex < 0 || playerIndex >= numPlayers) return;
        if (!isPaused[playerIndex] || isGameOver[playerIndex]) return;
        isPaused[playerIndex] = false;
        if (timelines[playerIndex] != null) timelines[playerIndex].play();
        if (controlPanels[playerIndex] != null) controlPanels[playerIndex].clearMessage();
    }

    public void togglePause(int playerIndex) {
        if (playerIndex < 0 || playerIndex >= numPlayers) return;
        if (isGameOver[playerIndex]) return;
        if (isPaused[playerIndex]) resumeGame(playerIndex);
        else pauseGame(playerIndex);
    }

    // --- Speed calculation (already present, needed by GameBoard/AI) ---
    public double calculateSpeedForLevel(int level) {
        double speed = BASE_SPEED * Math.pow(SPEED_FACTOR, level - 1);
        return Math.max(speed, MIN_SPEED);
    }

    public void showScoresIfTopTenOnExit() {
        for (int i = 0; i < getNumPlayers(); i++) {
            int score = scoreManager.getScore(i);
            boolean isTop = scoreManager.isTopScore(i);

            if (!scoreDialogShown[i] && score > 0 && isTop) {
                int playerTypeCode;

                String type = getPlayerType(i);

                if ("Human".equalsIgnoreCase(type)) playerTypeCode = 0;
                else if ("AI".equalsIgnoreCase(type)) playerTypeCode = 1;
                else if ("External".equalsIgnoreCase(type)) playerTypeCode = 2;
                else playerTypeCode = 0; // fallback

                Score.ScoreConfig configObj = new Score.ScoreConfig(
                        config.getCols(),
                        config.getRows(),
                        scoreManager.getInitialLevel(i),
                        playerTypeCode,
                        getNumPlayers() == 1 ? 0 : 1
                );

                ScoreDialog dialog = new ScoreDialog(scoreManager, i, configObj);
                dialog.showAndWait();
                markScoreDialogShown(i);
            }
        }
    }

    public boolean isScoreDialogShown(int playerIndex) {
        if (playerIndex < 0 || playerIndex >= numPlayers) return true; // safety
        return scoreDialogShown[playerIndex];
    }

    private void markScoreDialogShown(int playerIndex) {
        if (playerIndex >= 0 && playerIndex < numPlayers) scoreDialogShown[playerIndex] = true;
    }

    public void pauseAllPlayers() {
        for (int i = 0; i < numPlayers; i++) {
            pauseGame(i);
        }
    }

}
