package za.co.wethinkcode.robots.presentation.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class RobotClient {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 5000;

    public static void main(String[] args) {
        try (Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            // Send a launch command
            JsonObject request = new JsonObject();
            request.addProperty("robot", "Robot1");
            request.addProperty("command", "launch");
            request.add("arguments", JsonParser.parseString("[]").getAsJsonArray());
            out.println(request.toString());
            System.out.println("Sent: " + request.toString());

            String response = in.readLine();
            System.out.println("Received: " + response);

            // Send a move command
            request = new JsonObject();
            request.addProperty("robot", "Robot1");
            request.addProperty("command", "forward");
            request.add("arguments", JsonParser.parseString("[1]").getAsJsonArray());
            out.println(request.toString());
            System.out.println("Sent: " + request.toString());

            response = in.readLine();
            System.out.println("Received: " + response);

        } catch (Exception e) {
            System.err.println("Client error: " + e.getMessage());
        }
    }
}