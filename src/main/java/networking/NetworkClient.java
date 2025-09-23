package networking;

import java.io.*;
import java.net.*;
import com.google.gson.Gson;

public class NetworkClient {

    private Socket socket;
    private PrintWriter writer;
    private BufferedReader reader;
    private final String host;
    private final int port;
    private final Gson gson = new Gson();

    public NetworkClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public boolean connect() {
        try {
            socket = new Socket(host, port);
            writer = new PrintWriter(socket.getOutputStream(), true);
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            System.out.println("Connected to server: " + host + ":" + port);
            return true;
        } catch (IOException e) {
            System.err.println("Connection failed: " + e.getMessage());
            return false;
        }
    }

    public void disconnect() {
        try {
            if (socket != null) socket.close();
            if (writer != null) writer.close();
            if (reader != null) reader.close();
            System.out.println("Disconnected from server.");
        } catch (IOException e) {
            System.err.println("Error while closing: " + e.getMessage());
        }
    }

    // Send PureGame object as JSON
    public void sendGameState(PureGame game) {
        if (writer != null) {
            String json = gson.toJson(game);
            writer.println(json);
        }
    }

    // Read JSON from server and convert it into OpMove
    public OpMove receiveMove() {
        try {
            if (reader != null) {
                String json = reader.readLine();
                if (json != null) {
                    return gson.fromJson(json, OpMove.class);
                }
            }
        } catch (IOException e) {
            System.err.println("Error receiving: " + e.getMessage());
        }
        return null;
    }
}