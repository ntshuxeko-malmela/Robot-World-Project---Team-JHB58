package za.co.wethinkcode.robots.presentation.client;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.infrastructure.config.Config;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    private static String myRobotName;
    private static ClientConfiguration config;

    public static void main(String[] args) {
        try {
            // Initialize configuration
            config = ClientConfiguration.getInstance();
            config.loadConfig("config.properties");

            System.out.println("Starting robot client on " + config.getHost() + ":" + config.getPort() + "...");

            // Establish socket connection
            Socket socket = new Socket();
            SocketAddress socketAddress = new InetSocketAddress(config.getHost(), config.getPort());
            socket.connect(socketAddress, config.getConnectionTimeout());
            socket.setSoTimeout(config.getReadTimeout());
            PrintStream out = new PrintStream(socket.getOutputStream());
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            Scanner input = new Scanner(System.in);

            System.out.println("Connected! Ready to launch robot.");
            printHelp();

            // Handle launch process
            myRobotName = LaunchHandler.handleLaunchProcess(input, out, in, config);

            // Start server listener thread
            Thread listener = new Thread(() -> ServerCommunicator.listenToServer(in, myRobotName, config));
            listener.setDaemon(true);
            listener.start();

            // Main command loop
            while (true) {
                System.out.print(myRobotName + " > ");
                String cmd = input.nextLine().trim();
                if (cmd.isEmpty()) {
                    continue;
                }

                try {
                    // Validate input
                    ClientInputValidator.validateCommand(cmd, myRobotName);
                    JsonObject request = CommandParser.parseCommand(cmd, myRobotName);
                    out.println(request);
                    out.flush();
                } catch (IllegalArgumentException e) {
                    ClientErrorHandler.handleClientError(e, "Invalid command");
                    printHelp();
                } catch (Exception e) {
                    ClientErrorHandler.handleClientError(e, "Error processing command");
                }
            }
        } catch (IOException e) {
            ClientErrorHandler.handleConnectionError(e, "Connection failed");
        }
    }

    private static void printHelp() {
        System.out.println("Usage: launch <type> <name> [shields] [shots]");
        System.out.println("Available types: sniper (shields<=1, shots<=5), soldier (shields<=3, shots<=3), hitbot (shields<=5, shots<=5)");
        System.out.println("Commands: forward <steps>, back <steps>, turn <left|right>, look, fire, reload, repair, state, save <worldname>, restore <worldname>, help");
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