package za.co.wethinkcode.robots.presentation.server;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import za.co.wethinkcode.robots.application.Commands.server.DumpCommand;
import za.co.wethinkcode.robots.application.Commands.server.RestoreCommand;
import za.co.wethinkcode.robots.application.Commands.server.RobotsCommand;
import za.co.wethinkcode.robots.application.Commands.server.SaveCommand;
import za.co.wethinkcode.robots.application.services.MultiServerEngine;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.infrastructure.persistence.WorldDatabaseManager;
import za.co.wethinkcode.robots.presentation.server.console.ConsoleDisplayFormatter;
import za.co.wethinkcode.robots.presentation.server.console.MultiServers;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Scanner;

/**
 * Handles server commands, both console-based and client-based.
 */
public class ServerCommandHandler {
    private final World world;
    private final WorldDatabaseManager worldDatabaseManager;
    private final RobotCommandHandler robotCommandHandler;

    public ServerCommandHandler(World world, WorldDatabaseManager worldDatabaseManager) {
        this.world = world;
        this.worldDatabaseManager = worldDatabaseManager;
        this.robotCommandHandler = new RobotCommandHandler(world);
    }

    /**
     * Handles a single JSON command from a client.
     * @param commandJson The JSON command string.
     * @return The JSON response string.
     */
    public String handleCommand(String commandJson) {
        try {
            if (!ServerInputValidator.validateCommand(commandJson)) {
                return ServerErrorHandler.handleInvalidCommand(new IllegalArgumentException("Invalid command format")).toString();
            }

            JsonObject command = JsonParser.parseString(commandJson).getAsJsonObject();
            String cmd = command.get("command").getAsString().toLowerCase();

            switch (cmd) {
                case "save":
                    return handleSaveCommand(command);
                case "restore":
                    return handleRestoreCommand(command);
                case "dump":
                    return handleDumpCommand();
                case "robots":
                    return handleRobotsCommand();
                default:
                    return robotCommandHandler.processCommand(commandJson);
            }
        } catch (IllegalArgumentException e) {
            return ServerErrorHandler.handleInvalidCommand(e).toString();
        } catch (Exception e) {
            return ServerErrorHandler.handleGeneralError(e).toString();
        }
    }

    /**
     * Handles console commands from a Scanner input.
     * @param scanner The input scanner.
     * @param worldInstance The world instance.
     * @param server The MultiServerEngine instance.
     * @param servers The MultiServers instance.
     * @throws SQLException If a database error occurs.
     */
    public static void handleCommands(Scanner scanner, World worldInstance, MultiServerEngine server, MultiServers servers) throws SQLException {
        while (true) {
            System.out.print("Server Command> ");

            String input;
            try {
                input = readUserInput(scanner);
            } catch (Exception e) {
                System.out.println("Input error, shutting down server: " + e.getMessage());
                break;
            }
            String[] parts = input.split("\\s+");
            String command = parts[0].toLowerCase();

            if (processQuitCommand(command, server)) {
                return;
            }

            processOtherCommands(command, input, worldInstance, servers);
        }
    }

    private static String readUserInput(Scanner scanner) {
        return scanner.nextLine().toLowerCase().trim();
    }

    private static boolean processQuitCommand(String command, MultiServerEngine server) {
        if (command.equals("quit") || command.equals("shutdown")) {
            System.out.println("Shutting down server...");
            server.broadcastMessage("quit");
            try {
                server.shutdown();
            } catch (IOException e) {
                System.out.println("Error shutting down: " + e.getMessage());
            }
            return true;
        }
        return false;
    }

    private static void processOtherCommands(String command, String input, World worldInstance, MultiServers servers) throws SQLException {
        switch (command) {
            case "dump":
                DumpCommand.getInstance().dump(worldInstance);
                break;
            case "robots":
                RobotsCommand.getInstance().printRobots(worldInstance);
                break;
            case "save":
                SaveCommand.getInstance().handleInput(input, servers);
                break;
            case "restore":
                RestoreCommand.getInstance().handleInput(input);
                break;
            default:
                System.out.println("Unknown command: " + command);
                break;
        }
    }

    private String handleSaveCommand(JsonObject command) {
        if (!command.has("arguments") || command.getAsJsonArray("arguments").size() != 1) {
            return ServerErrorHandler.handleInvalidCommand(new IllegalArgumentException("Save command requires one argument: world_name")).toString();
        }
        String worldName = command.getAsJsonArray("arguments").get(0).getAsString();
        try {
            worldDatabaseManager.saveWorld(world, worldName);
            JsonObject data = new JsonObject();
            data.addProperty("message", "World '" + worldName + "' saved successfully");
            return ServerResponseFormatter.createSuccessResponse(data, "Saved").toString();
        } catch (Exception e) {
            return ServerErrorHandler.handleGeneralError(e).toString();
        }
    }

    private String handleRestoreCommand(JsonObject command) {
        if (!command.has("arguments") || command.getAsJsonArray("arguments").size() != 1) {
            return ServerErrorHandler.handleInvalidCommand(new IllegalArgumentException("Restore command requires one argument: world_name")).toString();
        }
        String worldName = command.getAsJsonArray("arguments").get(0).getAsString();
        try {
            World restoredWorld = worldDatabaseManager.restoreWorld(worldDatabaseManager.getConnection(), worldName);
            if (restoredWorld == null) {
                return ServerErrorHandler.handleInvalidCommand(new IllegalArgumentException("World '" + worldName + "' not found")).toString();
            }
            MultiServers.setWorldInstance(restoredWorld);
            JsonObject data = new JsonObject();
            data.addProperty("message", "World '" + worldName + "' restored successfully");
            return ServerResponseFormatter.createSuccessResponse(data, "Restored").toString();
        } catch (Exception e) {
            return ServerErrorHandler.handleGeneralError(e).toString();
        }
    }

    private String handleDumpCommand() {
        StringBuilder output = new StringBuilder();
        output.append("World State:\n");
        output.append("Dimensions: ").append(world.getWorldwidth()).append("x").append(world.getWorldheight()).append("\n");
        output.append("Robots:\n");
        for (Robot robot : world.getRobots()) {
            output.append("  - ").append(robot.getName())
                    .append(" (").append(robot.getType())
                    .append(") at ").append(robot.getPosition())
                    .append(", Direction: ").append(robot.getCurrentDirection())
                    .append(", Shields: ").append(robot.getShield())
                    .append(", Shots: ").append(robot.getShots())
                    .append(", Status: ").append(robot.getStatus()).append("\n");
        }
        output.append("Obstacles:\n");
        for (Obstacle obstacle : world.getObstacles()) {
            output.append("  - ").append(obstacle.getType())
                    .append(" at ").append(obstacle.getTopLeft())
                    .append(" to ").append(obstacle.getBottomRight()).append("\n");
        }
        JsonObject data = new JsonObject();
        data.addProperty("message", output.toString());
        return ServerResponseFormatter.createSuccessResponse(data, "Dump").toString();
    }

    private String handleRobotsCommand() {
        StringBuilder output = new StringBuilder();
        output.append("Robots:\n");
        for (Robot robot : world.getRobots()) {
            output.append("  - ").append(robot.getName())
                    .append(" (").append(robot.getType())
                    .append(") at ").append(robot.getPosition())
                    .append(", Direction: ").append(robot.getCurrentDirection())
                    .append(", Shields: ").append(robot.getShield())
                    .append(", Shots: ").append(robot.getShots())
                    .append(", Status: ").append(robot.getStatus()).append("\n");
        }
        JsonObject data = new JsonObject();
        data.addProperty("message", output.toString());
        return ServerResponseFormatter.createSuccessResponse(data, "Robots").toString();
    }
}