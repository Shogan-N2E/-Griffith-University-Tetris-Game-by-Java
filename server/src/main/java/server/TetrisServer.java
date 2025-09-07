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
            PureGame game = gson.fromJson(json, PureGame.class);

            // Here, implement AI logic to decide the best move
            // For demo, we just return opX=0 and opRotate=0
            OpMove move = new OpMove(0, 0);

            String response = gson.toJson(move);
            out.println(response);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // PureGame class (simplified)
    public static class PureGame {
        private int width;
        private int height;
        private int[][] cells;
        private int[][] currentShape;
        private int[][] nextShape;

        @Override
        public String toString() {
            return "PureGame{" +
                    "width=" + width +
                    ", height=" + height +
                    ", cells=" + Arrays.deepToString(cells) +
                    ", currentShape=" + Arrays.deepToString(currentShape) +
                    ", nextShape=" + Arrays.deepToString(nextShape) +
                    '}';
        }

        // Getters and setters (optional)
    }

    // OpMove record
    public record OpMove(int opX, int opRotate) {}
}
