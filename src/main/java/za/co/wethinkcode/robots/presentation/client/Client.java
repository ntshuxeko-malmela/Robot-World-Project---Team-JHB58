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
        loadConfig("config.properties");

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

            // Start listener thread
            Thread listener = new Thread(() -> ServerCommunicator.listenToServer(gameIn, myRobotName));
            listener.setDaemon(true);
            listener.start();

            // Command loop
            while (true) {
                String cmd = input.nextLine().trim();
                if (cmd.isEmpty()) {
                    continue;
                }

                try {
                    JsonObject request = CommandParser.parseCommand(cmd, myRobotName);
                    gameOut.println(request);
                    gameOut.flush();
                } catch (Exception e) {
                    System.out.println("Bad command: " + e.getMessage());
                    System.out.print(myRobotName + " > ");
                }
            }

        } catch (IOException e) {
            System.out.println("Connection failed: " + e.getMessage());
            System.out.println("Is the server running?");
        }
    }

    /**
     * Formats a JSON response received from the server into a user-friendly string.
     *
     * @param responseJson the raw JSON response from the server
     * @return a formatted response string
     */
    public static String formatServerResponse(JsonObject responseJson) {
        return ResponseFormatter.formatServerResponse(responseJson);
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

    /**
     * Formats the state of the game for a specific robot.
     *
     * @param state the JSON object containing the state
     * @param name the name of the robot whose state is being displayed
     * @return a formatted string representation of the state
     */
    public static String formatState(JsonObject state, String name) {
        return ResponseFormatter.showState(state, name);
    }

    /**
     * Builds a JSON command object that can be sent to the server.
     *
     * @param command the command string entered by the user
     * @param robotName the name of the robot executing the command
     * @return a JSON object representing the command
     */
    public static JsonObject buildJsonCommand(String command, String robotName) {
        return CommandParser.parseCommand(command, robotName);
    }
}
