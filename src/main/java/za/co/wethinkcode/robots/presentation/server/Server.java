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
 * Server class handles client connections and processes robot commands.
 * It manages robot states, executes commands, and sends responses back to clients.
 */
public class Server implements Runnable {
    private World world;
    private String robotName;
    private final Socket socket;

    /**
     * Constructor to initialize the server with a socket and world instance.
     *
     * @param socket        Client socket
     * @param worldInstance World instance for this server
     * @throws IOException If there is an I/O error during initialization
     */
    public Server(Socket socket, World worldInstance) throws IOException {
        String clientMachine = socket.getInetAddress().getHostName();
        System.out.println("Connection from " + clientMachine);
        MultiServers.printServerPrompt();
        this.world = worldInstance;
        this.socket = socket;
    }

    @Override
    public void run() {
        try (PrintStream out = new PrintStream(socket.getOutputStream());
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            String messageFromClient;
            while ((messageFromClient = in.readLine()) != null) {
                // Handle quit command
                if ("quit".equalsIgnoreCase(messageFromClient.trim())) {
                    sendQuit();
                    break;
                }

                try {
                    // Parse JSON request from client
                    JsonObject request = JsonParser.parseString(messageFromClient).getAsJsonObject();
                    robotName = request.get("robot").getAsString();

                    // Add this server to client handler map if not already present
                    MultiServers.getClientHandlerMap().putIfAbsent(robotName, this);

                    String commandName = request.get("command").getAsString();
                    JsonArray args = request.get("arguments").getAsJsonArray();

                    // Set the active robot in the world
                    world.setCurrentRobotByName(robotName);

                    // Execute command and get response
                    JsonObject response = handleCommand(commandName, args);

                    // Cleanup dead robots and print server prompt
                    MultiServers.printServerPrompt();
                    world.deleteDeadBots();

                    // Print formatted server response to console
                    System.out.println(ResponseFormatter.formatServerResponse(response.toString()));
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
     * Sends a repair message to the client with the updated robot state.
     */
    public void sendRepairMessage() {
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
            System.out.println("Repair message unable to send: " + e);
            throw new RuntimeException(e);
        }
    }

    /**
     * Sends a reload message to the client with the updated robot state.
     */
    public void sendReloadMessage() {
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
            System.out.println("Reload message unable to send: " + e);
            throw new RuntimeException(e);
        }
    }

    /**
     * Sends a quit message to the client and closes the connection.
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
     * Handles commands sent by the client.
     *
     * @param commandName Name of the command
     * @param args        Arguments for the command
     * @return JSON response for the client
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

            // Execute the command
            response = command.execute(world);
        } catch (Exception e) {
            response.addProperty("result", "ERROR");
            data.addProperty("message", "Invalid command arguments: " + e.getMessage());
            response.add("data", data);
            return response;
        }

        // Update robot state in response if command succeeded
        Robot currentRobot = world.getCurrentRobot();
        if (response.has("result") && "OK".equals(response.get("result").getAsString())) {
            response.add("state", getRobotState(currentRobot));
            if (currentRobot.getStatus() != OperationalStatus.DEAD) {
                currentRobot.setStatus(OperationalStatus.NORMAL);
            }
        }

        // Always reset status unless reload or repair
        if (!commandName.equals("reload") && !commandName.equals("repair")) {
            if (currentRobot != null && currentRobot.getStatus() != OperationalStatus.DEAD) {
                currentRobot.setStatus(OperationalStatus.NORMAL);
            }
        }

        return response;
    }

    /**
     * Helper method to safely get a robot's state as a JsonObject.
     * Handles both String and JsonObject return types from Robot.state().
     *
     * @param robot Robot whose state is requested
     * @return Robot state as JsonObject
     */
    private JsonObject getRobotState(Robot robot) {
        if (robot == null) return new JsonObject();

        try {
            // Try parsing as JSON string
            return JsonParser.parseString(robot.state().getAsString()).getAsJsonObject();
        } catch (Exception e) {
            // If already JsonObject, just return it
            if (robot.state() instanceof JsonObject jsonObj) {
                return jsonObj;
            }
            // Fallback empty object
            return new JsonObject();
        }
    }

    /**
     * Checks if the robot name is already taken in this world.
     *
     * @return true if the name exists, false otherwise
     */
    private boolean isRobotNameTaken() {
        return world.getRobots().stream().anyMatch(r -> r.getName().equals(robotName));
    }

    public void setWorld(World world) {
        this.world = world;
    }

    public World getWorld() {
        return world;
    }
}
