package za.co.wethinkcode.robots.presentation.server;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.application.Commands.robot.*;
import za.co.wethinkcode.robots.application.Commands.robot.look.LookCommand;
import za.co.wethinkcode.robots.domain.model.OperationalStatus;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.IWorldDataAccess;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.infrastructure.persistence.WorldDatabaseManager;
import za.co.wethinkcode.robots.presentation.server.console.MultiServers;

/**
 * Handles server-side commands received from clients or console.
 * Supports commands like save, restore, dump, robots, and robot movement.
 */
public class ServerCommandHandler {

    private final World world;
    private final IWorldDataAccess worldDatabaseManager;

    public ServerCommandHandler(World world, WorldDatabaseManager worldDatabaseManager) {
        this.world = world;
        this.worldDatabaseManager = worldDatabaseManager;
    }

    /**
     * Handles a JSON command request.
     *
     * @param request the JSON command request
     * @param world   the world instance (optional, can be same as this.world)
     * @return JsonObject response
     */
    public JsonObject handleCommand(JsonObject request, World world) {
        String commandName = request.get("command").getAsString().toLowerCase();
        String robotName = request.has("robot") ? request.get("robot").getAsString() : null;

        // Some tests don't use arguments array, so we create one if missing
        JsonArray args = new JsonArray();
        if (request.has("arguments")) {
            args = request.getAsJsonArray("arguments");
        } else if (request.has("steps")) {
            args.add(request.get("steps").getAsInt());
        }

        JsonObject response;
        try {
            switch (commandName) {
                // ======== DATABASE COMMANDS ========
                case "save" -> response = JsonParser.parseString(handleSaveCommand(request)).getAsJsonObject();
                case "restore" -> response = JsonParser.parseString(handleRestoreCommand(request)).getAsJsonObject();
                case "dump" -> response = JsonParser.parseString(handleDumpCommand()).getAsJsonObject();
                case "robots" -> response = JsonParser.parseString(handleRobotsCommand()).getAsJsonObject();

                // ======== ROBOT COMMANDS ========
                case "launch", "forward", "back", "turn", "state", "look", "help",
                     "fire", "reload", "repair" -> response = handleRobotCommand(commandName, robotName, args);
                default -> response = ServerErrorHandler.handleInvalidCommand(
                        new IllegalArgumentException("Unsupported command: " + commandName));
            }
        } catch (Exception e) {
            response = ServerErrorHandler.handleGeneralError(e);
        }

        return response;
    }

    /**
     * Executes robot-related commands and attaches robot state to response.
     */
    private JsonObject handleRobotCommand(String commandName, String robotName, JsonArray args) {
        JsonObject response;
        Command command;

        try {
            switch (commandName) {
                case "launch" -> command = LaunchCommand.getInstance(robotName, args);
                case "forward" -> command = MoveCommand.getInstance("forward", String.valueOf(args.get(0).getAsInt()));
                case "back" -> command = MoveCommand.getInstance("back", String.valueOf(args.get(0).getAsInt()));
                case "turn" -> command = TurnCommand.getInstance(args.get(0).getAsString());
                case "state" -> command = StateCommand.getInstance();
                case "look" -> command = LookCommand.getInstance();
                case "help" -> command = HelpCommand.getInstance();
                case "fire" -> command = FireCommand.getInstance();
                case "reload" -> command = ReloadCommand.getInstance();
                case "repair" -> command = RepairCommand.getInstance();
                default -> throw new IllegalArgumentException("Unsupported robot command");
            }
        } catch (Exception e) {
            JsonObject error = new JsonObject();
            error.addProperty("result", "ERROR");
            JsonObject data = new JsonObject();
            data.addProperty("message", "Invalid command arguments");
            error.add("data", data);
            return error;
        }

        // Execute the command
        response = command.execute(world);

        // Safely attach robot state
        Robot robot = world.getRobotByName(robotName);
        if (robot != null) {
            response.add("state", robot.state());
            if (robot.getStatus() != OperationalStatus.DEAD) {
                robot.setStatus(OperationalStatus.NORMAL);
            }
        }

        return response;
    }

    // ======== EXISTING ADMIN COMMANDS BELOW ========

    private String handleSaveCommand(JsonObject command) {
        String worldName = command.getAsJsonArray("arguments").get(0).getAsString();
        try {
            world.setName(worldName);
            worldDatabaseManager.saveWorld(world, worldName);
            JsonObject data = new JsonObject();
            data.addProperty("message", "World '" + worldName + "' saved successfully");
            return ServerResponseFormatter.createSuccessResponse(data, "Saved").toString();
        } catch (Exception e) {
            return ServerErrorHandler.handleGeneralError(e).toString();
        }
    }

    private String handleRestoreCommand(JsonObject command) {
        String worldName = command.getAsJsonArray("arguments").get(0).getAsString();
        try {
            var restoredWorld = worldDatabaseManager.loadWorld(worldName);
            if (restoredWorld == null) {
                return ServerErrorHandler.handleInvalidCommand(
                        new IllegalArgumentException("World '" + worldName + "' not found")
                ).toString();
            }
            MultiServers.setWorldInstance(restoredWorld.getFirst());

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
        int width = world.getBOTTOM_RIGHT().getX() + 1;
        int height = world.getBOTTOM_RIGHT().getY() + 1;
        output.append("Dimensions: ").append(width).append("x").append(height).append("\n");
        output.append("Robots:\n");
        for (Robot robot : world.getRobots()) {
            output.append("  - ").append(robot.getName())
                    .append(" (").append(robot.getType()).append(") at ").append(robot.getPosition())
                    .append(", Direction: ").append(robot.getCurrentDirection())
                    .append(", Shields: ").append(robot.getShield())
                    .append(", Shots: ").append(robot.getShots())
                    .append(", Status: ").append(robot.getStatus())
                    .append("\n");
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
                    .append(" (").append(robot.getType()).append(") at ").append(robot.getPosition())
                    .append(", Direction: ").append(robot.getCurrentDirection())
                    .append(", Shields: ").append(robot.getShield())
                    .append(", Shots: ").append(robot.getShots())
                    .append(", Status: ").append(robot.getStatus())
                    .append("\n");
        }
        JsonObject data = new JsonObject();
        data.addProperty("message", output.toString());
        return ServerResponseFormatter.createSuccessResponse(data, "Robots").toString();
    }
}
