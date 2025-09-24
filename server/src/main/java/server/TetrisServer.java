package server;

import com.google.gson.Gson;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Arrays;

public class TetrisServer {

    public static void main(String[] args) {
        int port = 3000;
        System.out.println("TetrisServer running on port " + port);

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (true) {
                Socket client = serverSocket.accept();
                new Thread(() -> handleClient(client)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void handleClient(Socket client) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
             PrintWriter out = new PrintWriter(client.getOutputStream(), true)) {

            Gson gson = new Gson();
            String json = in.readLine();

            // DEBUG: print raw JSON from client
            System.out.println("[TetrisServer] Raw JSON received: " + json);

            PureGame game = gson.fromJson(json, PureGame.class);

            // Fallback test state if parsing failed
            if (game == null || game.getCurrentShape() == null || game.getCells() == null) {
                System.out.println("[TetrisServer] WARNING: Parsed game is null, using test game state!");
                game = new PureGame();
                game.cells = new int[20][10]; // empty board
                game.currentShape = new int[][] { {0,0}, {1,0}, {0,1}, {1,1} }; // 2x2 block for testing
            }

            System.out.println("[TetrisServer] Parsed game state: currentShape=" +
                    Arrays.deepToString(game.getCurrentShape()) +
                    ", board=" + Arrays.deepToString(game.getCells()));

            OpMove move = computeBestMove(game);

            String response = gson.toJson(move);
            out.println(response);
            System.out.println("[TetrisServer] Sending move: " + move);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /** --- Simple Tetris AI --- */
    private static OpMove computeBestMove(PureGame game) {
        int[][] original = game.getCurrentShape();
        int[][] board = game.getCells();

        int bestX = 0;
        int bestRotate = 0;
        double bestScore = Double.NEGATIVE_INFINITY;

        int width = game.getWidth() > 0 ? game.getWidth() : 10;

        for (int rot = 0; rot < 4; rot++) {
            int[][] shape = rotateBlocks(original, rot);
            int minCol = 0;
            int maxCol = width - getShapeWidth(shape);

            for (int col = minCol; col <= maxCol; col++) {
                int row = getDropRow(board, shape, col);
                double score = evaluateBoard(board, shape, row, col);

                if (score > bestScore) {
                    bestScore = score;
                    bestX = col;
                    bestRotate = rot;
                }
            }
        }

        return new OpMove(bestX, bestRotate);
    }

    /** --- Evaluation --- */
    private static double evaluateBoard(int[][] board, int[][] shape, int row, int col) {
        int[][] temp = copyBoard(board);

        for (int[] block : shape) {
            int r = row + block[1];
            int c = col + block[0];
            if (r >= 0 && r < temp.length && c >= 0 && c < temp[0].length) {
                temp[r][c] = 1;
            }
        }

        int aggregateHeight = getAggregateHeight(temp);
        int completeLines = countFullLines(temp);
        int holes = countHoles(temp);
        int bumpiness = getBumpiness(temp);

        return -0.51066 * aggregateHeight
                + 0.760666 * completeLines
                - 0.35663 * holes
                - 0.184483 * bumpiness;
    }

    private static int[][] copyBoard(int[][] board) {
        int[][] copy = new int[board.length][board[0].length];
        for (int i = 0; i < board.length; i++) System.arraycopy(board[i], 0, copy[i], 0, board[0].length);
        return copy;
    }

    private static int getAggregateHeight(int[][] board) {
        int sum = 0;
        for (int c = 0; c < board[0].length; c++) {
            for (int r = 0; r < board.length; r++) {
                if (board[r][c] != 0) {
                    sum += board.length - r;
                    break;
                }
            }
        }
        return sum;
    }

    private static int countFullLines(int[][] board) {
        int lines = 0;
        for (int r = 0; r < board.length; r++) {
            boolean full = true;
            for (int c = 0; c < board[0].length; c++) {
                if (board[r][c] == 0) full = false;
            }
            if (full) lines++;
        }
        return lines;
    }

    private static int countHoles(int[][] board) {
        int holes = 0;
        for (int c = 0; c < board[0].length; c++) {
            boolean blockAbove = false;
            for (int r = 0; r < board.length; r++) {
                if (board[r][c] != 0) blockAbove = true;
                else if (blockAbove) holes++;
            }
        }
        return holes;
    }

    private static int getBumpiness(int[][] board) {
        int bumpiness = 0;
        int[] heights = new int[board[0].length];
        for (int c = 0; c < board[0].length; c++) {
            for (int r = 0; r < board.length; r++) {
                if (board[r][c] != 0) {
                    heights[c] = board.length - r;
                    break;
                }
            }
        }
        for (int c = 0; c < heights.length - 1; c++) {
            bumpiness += Math.abs(heights[c] - heights[c + 1]);
        }
        return bumpiness;
    }

    /** --- Tetromino Helpers --- */
    private static int getDropRow(int[][] board, int[][] shape, int col) {
        int row = 0, h = board.length, w = board[0].length;
        outer:
        for (row = 0; row < h; row++) {
            for (int[] block : shape) {
                int r = row + block[1];
                int c = col + block[0];
                if (r >= h || c < 0 || c >= w || board[r][c] != 0) {
                    row--;
                    break outer;
                }
            }
        }
        return Math.max(0, row);
    }

    private static int[][] rotateBlocks(int[][] blocks, int times) {
        int[][] result = copyBlocks(blocks);
        for (int t = 0; t < times; t++) {
            int rows = result.length, cols = result[0].length;
            int[][] rotated = new int[cols][rows];
            for (int r = 0; r < rows; r++)
                for (int c = 0; c < cols; c++)
                    rotated[c][rows - r - 1] = result[r][c];
            result = rotated;
        }
        return result;
    }

    private static int getShapeWidth(int[][] shape) {
        int max = 0;
        for (int[] b : shape) if (b[0] > max) max = b[0];
        return max + 1;
    }

    private static int[][] copyBlocks(int[][] blocks) {
        int[][] copy = new int[blocks.length][];
        for (int i = 0; i < blocks.length; i++) copy[i] = blocks[i].clone();
        return copy;
    }

    /** --- PureGame DTO --- */
    public static class PureGame {
        private int width;
        private int height;
        private int[][] cells;
        private int[][] currentShape;
        private int[][] nextShape;

        public int getWidth() { return width; }
        public int getHeight() { return height; }
        public int[][] getCells() { return cells; }
        public int[][] getCurrentShape() { return currentShape; }
        public int[][] getNextShape() { return nextShape; }
    }

    /** --- OpMove DTO --- */
    public static class OpMove {
        private int opX;
        private int opRotate;

        public OpMove() {}
        public OpMove(int opX, int opRotate) { this.opX = opX; this.opRotate = opRotate; }

        public int getOpX() { return opX; }
        public void setOpX(int opX) { this.opX = opX; }
        public int getOpRotate() { return opRotate; }
        public void setOpRotate(int opRotate) { this.opRotate = opRotate; }

        @Override
        public String toString() {
            return "OpMove{" + "opX=" + opX + ", opRotate=" + opRotate + '}';
        }
    }
}
