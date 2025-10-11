package za.co.wethinkcode.robots.presentation.client;

import com.google.gson.*;
import java.io.*;
import java.net.*;
import java.net.http.HttpClient;
import java.util.Scanner;
import static za.co.wethinkcode.robots.infrastructure.config.Config.*;

/**
 * The {@code Client} class represents the entry point for a robot client in the RobotWorld system.
 * <p>
 * It is responsible for:
 * <ul>
 *   <li>Launching a robot using the API server (via HTTP)</li>
 *   <li>Connecting to the game server (via socket)</li>
 *   <li>Sending commands entered by the user to the server</li>
 *   <li>Listening for and formatting responses from the server</li>
 * </ul>
 * <p>
 * The client uses a combination of HTTP (for launch) and raw sockets (for game communication).
 */
public class Client {

    /** The name of the robot controlled by this client. */
    private static String myRobotName;


    /** Socket used for communication with the game server. */
    private static Socket gameSocket;

    /** Output stream for sending commands to the server. */
    private static PrintStream gameOut;

    /** Input stream for receiving messages from the server. */
    private static BufferedReader gameIn;

    /** HTTP client used to communicate with the API server for launch commands. */
    private static final HttpClient httpClient = HttpClient.newHttpClient();

    /** Base URL for the API server used during robot launch. */
    private static final String API_BASE_URL = "http://localhost:5050";

    /**
     * Main entry point for the client application.
     * <p>
     * - Loads configuration from {@code config.properties}.
     * - Handles the robot launch process (via {@link LaunchHandler}).
     * - Establishes a socket connection to the game server.
     * - Starts a listener thread for incoming server messages.
     * - Enters a command loop for user input.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        loadConfig("config.json");

        System.out.println("Starting robot client...");

        try {
            // Launch phase
            System.out.println("===Launch Phase===");
            System.out.println("Connected! Ready to launch robot.");
            System.out.println("Usage: launch <type> <name>");
            System.out.println("Available types: sniper, soldier, hitbot");

            Scanner input = new Scanner(System.in);
            myRobotName = LaunchHandler.handleLaunchProcess(input);

            // Connect to the game server
            System.out.println("Connecting to game server....");
            gameSocket = new Socket(HOST, PORT);
            gameOut = new PrintStream(gameSocket.getOutputStream());
            gameIn = new BufferedReader(new InputStreamReader(gameSocket.getInputStream()));

            // Start listener thread for server messages
            new Thread(Client::listenForServerMessages).start();

            // Command loop
            while (true) {
                System.out.print(myRobotName + "> ");
                String command = input.nextLine().trim();
                if ("quit".equalsIgnoreCase(command)) {
                    sendCommandToServer(command);
                    break;
                }
                sendCommandToServer(command);
            }
        } catch (IOException e) {
            System.err.println("Connection error: " + e.getMessage());
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            closeResources();
        }
    }

    /**
     * Listens for messages from the server and prints formatted responses.
     */
    private static void listenForServerMessages() {
        try {
            String response;
            while ((response = gameIn.readLine()) != null) {
                JsonObject responseJson = new JsonObject().getAsJsonObject(response);
                System.out.println(ResponseFormatter.formatServerResponse(responseJson.toString()));
            }
        } catch (IOException e) {
            System.err.println("Error receiving server message: " + e.getMessage());
        }
    }

    /**
     * Sends a command to the server in JSON format.
     *
     * @param command The command string to send
     */
    private static void sendCommandToServer(String command) {
        try {
            JsonObject request = buildRequestJson(command);
            gameOut.println(request.toString());
        } catch (Exception e) {
            System.err.println("Error sending command: " + e.getMessage());
        }
    }

    /**
     * Builds a JSON request object from a command string.
     *
     * @param command The command string (e.g., "forward 5")
     * @return JsonObject representing the request
     */
    private static JsonObject buildRequestJson(String command) {
        JsonObject request = new JsonObject();
        request.addProperty("robot", myRobotName);
        String[] parts = command.split(" ");
        request.addProperty("command", parts[0]);
        JsonArray args = new JsonArray();
        for (int i = 1; i < parts.length; i++) {
            args.add(parts[i]);
        }
        request.add("arguments", args);
        return request;
    }

    /**
     * Closes all client resources (socket, streams).
     */
    private static void closeResources() {
        try {
            if (gameIn != null) gameIn.close();
            if (gameOut != null) gameOut.close();
            if (gameSocket != null) gameSocket.close();
        } catch (IOException e) {
            System.err.println("Error closing resources: " + e.getMessage());
        }
    }

    /**
     * Formats a JSON response received from the server into a user-friendly string.
     *
     * @param responseJson the raw JSON response from the server
     * @return a formatted response string
     */
    public static String formatServerResponse(JsonObject responseJson) {
        return ResponseFormatter.formatServerResponse(responseJson.toString());
    }

    /**
     * Formats the state of the game from a JSON object.
     *
     * @param state the JSON object containing the state
     * @return a formatted string representation of the state
     */
    public static String formatState(JsonObject state) {
        return ResponseFormatter.showState(state);
    }
}