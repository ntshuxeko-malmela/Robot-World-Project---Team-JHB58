package za.co.wethinkcode.robots.presentation.server;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.application.Commands.robot.*;
import za.co.wethinkcode.robots.application.Commands.robot.look.LookCommand;
import za.co.wethinkcode.robots.domain.model.OperationalStatus;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.presentation.client.ResponseFormatter;
import za.co.wethinkcode.robots.presentation.server.console.MultiServers;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.Socket;
import java.net.SocketException;

/**
 * Handles an individual client connection for the robot server.
 * Each instance manages one client socket, processes incoming commands,
 * updates the world state, and sends JSON responses back to the client.
 */
public class Server implements Runnable {
    private World world;
    private String robotName;
    private final Socket socket;

    /**
     * Constructs a new Server instance for handling a client connection.
     *
     * @param socket        The client socket to communicate with.
     * @param worldInstance The World instance the server operates on.
     * @throws IOException If an I/O error occurs when obtaining socket streams.
     */
    public Server(Socket socket, World worldInstance) throws IOException {
        this.socket = socket;
        this.world = worldInstance;

        // Print client connection info
        String clientMachine = socket.getInetAddress().getHostName();
        System.out.println("Connection from " + clientMachine);
        MultiServers.printServerPrompt();
    }

    /**
     * The main execution loop of the server.
     * Reads messages from the client, parses JSON commands, executes them,
     * and sends JSON responses back to the client.
     */
    @Override
    public void run() {
        try (PrintStream out = new PrintStream(socket.getOutputStream());
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            String messageFromClient;
            while ((messageFromClient = in.readLine()) != null) {

                // Handle simple "quit" command
                if ("quit".equalsIgnoreCase(messageFromClient.trim())) {
                    sendQuit();
                    break;
                }

                try {
                    JsonObject request = JsonParser.parseString(messageFromClient).getAsJsonObject();
                    robotName = request.get("robot").getAsString();

                    // Register this server in the client map if not already present
                    MultiServers.getClientHandlerMap().putIfAbsent(robotName, this);

                    String commandName = request.get("command").getAsString();
                    JsonArray args = request.get("arguments").getAsJsonArray();

                    // Set the current robot in the world for command execution
                    world.setCurrentRobotByName(robotName);

                    // Execute the command
                    JsonObject response = handleCommand(commandName, args);

                    // Cleanup dead robots and print server prompt
                    MultiServers.printServerPrompt();
                    world.deleteDeadBots();

                    // Print formatted response to server console
                    System.out.println(ResponseFormatter.formatServerResponse(response.toString()));

                    // Send response to client
                    out.println(response);

                } catch (Exception e) {
                    System.out.println("Error parsing client message: " + messageFromClient + " - " + e.getMessage());
                    break;
                }
            }
        } catch (SocketException e) {
            System.out.println("Client Socket has been closed: " + e.getMessage());
        } catch (IOException ex) {
            System.out.println("Error reading client input: " + ex.getMessage());
            throw new RuntimeException(ex);
        }
    }

    /**
     * Sends a repair message to the client including the current robot state.
     */
    public void sendRepairMessage() {
        sendStateMessage("Repair");
    }

    /**
     * Sends a reload message to the client including the current robot state.
     */
    public void sendReloadMessage() {
        sendStateMessage("Reload");
    }

    /**
     * Sends a quit message to the client, closes the socket, and removes this server from the client map.
     */
    public void sendQuit() {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();
        response.addProperty("result", "OK");
        data.addProperty("message", "QUIT");
        response.add("data", data);

        try {
            PrintStream out = new PrintStream(socket.getOutputStream());
            out.println(response);
            socket.close();
            MultiServers.getClientHandlerMap().remove(robotName);
        } catch (IOException e) {
            System.out.println("Quit message unable to send: " + e);
            throw new RuntimeException(e);
        }
    }

    /**
     * Handles a command from the client and returns the response.
     *
     * @param commandName The command to execute.
     * @param args        The command arguments.
     * @return A JSON object containing the result of command execution.
     */
    private JsonObject handleCommand(String commandName, JsonArray args) {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();
        System.out.println("\nName: " + robotName + " , Command: " + commandName + " , Arguments: " + args);
        Command command;

        try {
            switch (commandName) {
                case "launch" -> {
                    if (isRobotNameTaken()) {
                        response.addProperty("result", "ERROR");
                        data.addProperty("message", "Too many of you in this world");
                        response.add("data", data);
                        return response;
                    }
                    command = LaunchCommand.getInstance(robotName, args);
                }
                case "forward" -> command = MoveCommand.getInstance("forward", String.valueOf(args.get(0).getAsInt()));
                case "back" -> command = MoveCommand.getInstance("back", String.valueOf(args.get(0).getAsInt()));
                case "turn" -> command = TurnCommand.getInstance(String.valueOf(args.get(0)));
                case "state" -> command = StateCommand.getInstance();
                case "look" -> command = LookCommand.getInstance();
                case "help" -> command = HelpCommand.getInstance();
                case "fire" -> command = FireCommand.getInstance();
                case "reload" -> command = ReloadCommand.getInstance();
                case "repair" -> command = RepairCommand.getInstance();
                case "orientation" -> {
                    response.addProperty("result", "OK");
                    data.addProperty("message", "Done");
                    data.addProperty("orientation", world.getCurrentRobot().getCurrentDirection().toString());
                    response.add("data", data);
                    return response;
                }
                default -> throw new IllegalArgumentException("Unsupported command");
            }

            response = command.execute(world);

        } catch (Exception e) {
            response.addProperty("result", "ERROR");
            data.addProperty("message", "Invalid command arguments: " + e.getMessage());
            response.add("data", data);
            return response;
        }

        Robot currentRobot = world.getCurrentRobot();

        if ("OK".equals(response.get("result").getAsString())) {
            response.add("state", getRobotState(currentRobot));
            if (currentRobot.getStatus() != OperationalStatus.DEAD) {
                currentRobot.setStatus(OperationalStatus.NORMAL);
            }
        }

        if (!commandName.equals("reload") && !commandName.equals("repair") &&
                currentRobot != null && currentRobot.getStatus() != OperationalStatus.DEAD) {
            currentRobot.setStatus(OperationalStatus.NORMAL);
        }

        return response;
    }

    /**
     * Returns the JSON state of the robot.
     *
     * @param robot Robot instance.
     * @return JSON representation of the robot state.
     */
    private JsonObject getRobotState(Robot robot) {
        if (robot == null) return new JsonObject();
        return robot.state(); // Robot.state() already returns JsonObject
    }

    /**
     * Checks whether the robot name is already present in the world.
     *
     * @return true if the name is taken, false otherwise
     */
    private boolean isRobotNameTaken() {
        return world.getRobots().stream().anyMatch(r -> r.getName().equals(robotName));
    }

    /**
     * Updates the world instance associated with this server.
     *
     * @param world The new world instance.
     */
    public void setWorld(World world) {
        this.world = world;
    }

    /**
     * Returns the current world instance for this server.
     *
     * @return The world instance.
     */
    public World getWorld() {
        return world;
    }

    /**
     * Helper method to send repair or reload responses.
     *
     * @param messageType "Repair" or "Reload"
     */
    private void sendStateMessage(String messageType) {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();
        response.addProperty("result", "OK");
        data.addProperty("message", "Done");
        response.add("data", data);
        response.add("state", getRobotState(world.getCurrentRobot()));

        try {
            PrintStream out = new PrintStream(socket.getOutputStream());
            out.println(response);
        } catch (IOException e) {
            System.out.println(messageType + " message unable to send: " + e);
            throw new RuntimeException(e);
        }
    }
}
