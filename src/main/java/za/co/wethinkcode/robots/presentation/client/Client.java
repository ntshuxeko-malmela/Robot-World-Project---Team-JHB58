package za.co.wethinkcode.robots.presentation.client;

import com.google.gson.*;
import java.io.*;
import java.net.*;
import java.net.http.HttpClient;
import java.util.Scanner;
import static za.co.wethinkcode.robots.infrastructure.config.Config.*;

public class Client {

    private static String myRobotName;
    // Socket connection for normal commands
    private static Socket gameSocket;
    private static PrintStream gameOut;
    private static BufferedReader gameIn;

    // HTTP client for launch commands
    private static final HttpClient httpClient = HttpClient.newHttpClient();
    private static final String API_BASE_URL = "http://localhost:5050";

    public static void main(String[] args) {
        loadConfig("config.properties");

        System.out.println("Starting robot client...");

        try {

            System.out.println("===Launch Phase===");
            System.out.println("Connected! Ready to launch robot.");
            System.out.println("Usage: launch <type> <name>");
            System.out.println("Usage: launch <type> <name>");
            System.out.println("Available types: sniper, soldier, hitbot");

            Scanner input = new Scanner(System.in);
            myRobotName = LaunchHandler.handleLaunchProcess(input);

            System.out.println("Connecting to game server....");
            gameSocket = new Socket(HOST, PORT);
            gameOut= new PrintStream(gameSocket.getOutputStream());
            gameIn= new BufferedReader(new InputStreamReader(gameSocket.getInputStream()));




            Thread listener = new Thread(() -> ServerCommunicator.listenToServer(gameIn, myRobotName));
            listener.setDaemon(true);
            listener.start();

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

    public static String formatServerResponse(JsonObject responseJson) {
        return ResponseFormatter.formatServerResponse(responseJson);
    }

    public static String formatState(JsonObject state) {
        return ResponseFormatter.showState(state);
    }

    public static String formatState(JsonObject state, String name) {
        return ResponseFormatter.showState(state, name);
    }

    public static JsonObject buildJsonCommand(String command, String robotName) {
        return CommandParser.parseCommand(command, robotName);
    }
}
