package za.co.wethinkcode.robots.application.services;

import za.co.wethinkcode.robots.application.Commands.server.*;
import za.co.wethinkcode.robots.application.dto.ServerCommandRequest;
import za.co.wethinkcode.robots.application.dto.ServerCommandResponse;
import za.co.wethinkcode.robots.application.interfaces.CommandHandler;
import za.co.wethinkcode.robots.application.interfaces.WorldService;
import za.co.wethinkcode.robots.application.interfaces.WorldOperations;
import za.co.wethinkcode.robots.application.adapters.WorldServiceAdapter;
import za.co.wethinkcode.robots.infrastructure.server.ServerCommandProcessor;
import com.google.gson.JsonObject;
import java.util.List;

/**
 * Application service for handling server commands
 * This service coordinates command execution without depending on domain layer
 * Implements the application interface to follow proper dependency flow
 */
public class ServerCommandApplicationService implements CommandHandler {
    private final ServerCommandProcessor commandProcessor;
    private final WorldService worldService;

    public ServerCommandApplicationService(ServerCommandProcessor commandProcessor, WorldService worldService) {
        this.commandProcessor = commandProcessor;
        this.worldService = worldService;
    }

    /**
     * Processes server commands and returns a response
     * Implementation of the domain interface
     */
    @Override
    public String processCommand(String command, String argument, int port, int width, int height, String obstacle) {
        try {
            ServerCommandRequest request = new ServerCommandRequest(
                command, argument, port, width, height, obstacle
            );

            ServerCommandResponse response = processServerCommand(request);
            return response.toString();
        } catch (Exception e) {
            return "Error processing command: " + e.getMessage();
        }
    }

    /**
     * Internal method to process server commands and return a response
     */
    private ServerCommandResponse processServerCommand(ServerCommandRequest request) {
        try {
            String command = request.getCommand().toLowerCase().trim();

            switch (command) {
                case "help":
                    return executeHelpCommand();
                case "dump":
                    return executeDumpCommand();
                case "robots":
                    return executeRobotsCommand();
                case "save":
                    return executeSaveCommand(request.getArgument());
                case "restore":
                    return executeRestoreCommand(request.getArgument());
                case "status":
                    return executeStatusCommand(request);
                case "quit":
                    return executeQuitCommand();
                default:
                    return new ServerCommandResponse(false, "Unknown command: " + command + ". Type 'help' for available commands.");
            }
        } catch (Exception e) {
            return new ServerCommandResponse(false, "Error processing command: " + e.getMessage());
        }
    }

    private ServerCommandResponse executeHelpCommand() {
        // Provide server help response directly from application layer
        String helpMessage = "Available server commands:\n" +
                           "  help     - Show this help message\n" +
                           "  status   - Show server status\n" +
                           "  dump     - Show world state\n" +
                           "  robots   - List active robots\n" +
                           "  save <file>   - Save world state\n" +
                           "  restore <file> - Restore world state\n" +
                           "  quit     - Shutdown server";
        return new ServerCommandResponse(true, helpMessage);
    }

    private ServerCommandResponse executeDumpCommand() {
        // Actually execute the DumpCommand class
        try {
            WorldServiceAdapter worldOps = new WorldServiceAdapter(worldService);
            DumpCommand dumpCommand = DumpCommand.getInstance();
            JsonObject result = dumpCommand.execute(worldOps);
            return new ServerCommandResponse(true, extractMessage(result));
        } catch (Exception e) {
            return new ServerCommandResponse(false, "Failed to dump world state: " + e.getMessage());
        }
    }

    private ServerCommandResponse executeRobotsCommand() {
        // Actually execute the RobotsCommand class
        try {
            WorldServiceAdapter worldOps = new WorldServiceAdapter(worldService);
            RobotsCommand robotsCommand = RobotsCommand.getInstance();
            JsonObject result = robotsCommand.execute(worldOps);
            return new ServerCommandResponse(true, extractMessage(result));
        } catch (Exception e) {
            return new ServerCommandResponse(false, "Failed to get robots: " + e.getMessage());
        }
    }

    private ServerCommandResponse executeSaveCommand(String filename) {
        if (filename == null || filename.trim().isEmpty()) {
            return new ServerCommandResponse(false, "Save command requires a filename argument");
        }

        // Actually execute the SaveCommand class
        try {
            WorldServiceAdapter worldOps = new WorldServiceAdapter(worldService);
            SaveCommand saveCommand = SaveCommand.getInstance();
            saveCommand.setArgument(filename);
            JsonObject result = saveCommand.execute(worldOps);
            return new ServerCommandResponse(true, extractMessage(result));
        } catch (Exception e) {
            return new ServerCommandResponse(false, "Failed to save world state: " + e.getMessage());
        }
    }

    private ServerCommandResponse executeRestoreCommand(String filename) {
        if (filename == null || filename.trim().isEmpty()) {
            return new ServerCommandResponse(false, "Restore command requires a filename argument");
        }

        // Actually execute the RestoreCommand class
        try {
            WorldServiceAdapter worldOps = new WorldServiceAdapter(worldService);
            RestoreCommand restoreCommand = RestoreCommand.getInstance();
            restoreCommand.setArgument(filename);
            JsonObject result = restoreCommand.execute(worldOps);
            return new ServerCommandResponse(true, extractMessage(result));
        } catch (Exception e) {
            return new ServerCommandResponse(false, "Failed to restore world state: " + e.getMessage());
        }
    }

    private ServerCommandResponse executeStatusCommand(ServerCommandRequest request) {
        String statusInfo = String.format(
            "Server Status:%n" +
            "Port: %d%n" +
            "World size: %dx%d%n" +
            "Obstacles: %s%n" +
            "Active robots: %d",
            request.getPort(),
            request.getWidth(),
            request.getHeight(),
            request.getObstacle(),
            worldService.getRobots().size()
        );
        return new ServerCommandResponse(true, statusInfo);
    }

    private ServerCommandResponse executeQuitCommand() {
        // Handle the quit command to disconnect all robots and end the world
        try {
            // Disconnect all robots and clear the world
            worldService.executeCommand("disconnectAll");
            worldService.executeCommand("shutdown");

            return new ServerCommandResponse(true, "Server shutting down. All robots disconnected and world ended.");
        } catch (Exception e) {
            return new ServerCommandResponse(false, "Error during shutdown: " + e.getMessage());
        }
    }

    private String extractMessage(JsonObject jsonResponse) {
        try {
            if (jsonResponse != null && jsonResponse.has("data")) {
                JsonObject data = jsonResponse.getAsJsonObject("data");
                if (data != null && data.has("message")) {
                    return data.get("message").getAsString();
                }
            }
        } catch (Exception e) {
            // If JSON parsing fails, return the string representation
            return jsonResponse != null ? jsonResponse.toString() : "No response";
        }
        return jsonResponse != null ? jsonResponse.toString() : "No response";
    }
}
