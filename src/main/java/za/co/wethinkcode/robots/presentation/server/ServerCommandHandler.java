package za.co.wethinkcode.robots.presentation.server;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.IWorldDataAccess;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.infrastructure.persistence.WorldDatabaseManager;
import za.co.wethinkcode.robots.presentation.server.console.MultiServers;


/**
 * Handles server-side commands received from clients or console.
 */
public class ServerCommandHandler {
    private final World world;
    private final IWorldDataAccess worldDatabaseManager;

    public ServerCommandHandler(World world, WorldDatabaseManager worldDatabaseManager) {
        this.world = world;
        this.worldDatabaseManager = worldDatabaseManager;
    }

    /**
     * Handles a command from a JSON request.
     *
     * @param request The JSON request object
     * @return JsonObject response
     */
    public JsonObject handleCommand(JsonObject request, World world) {
        String command = request.get("command").getAsString().toLowerCase();
        try {
            return (JsonObject) switch (command) {
                case "save" -> JsonParser.parseString(handleSaveCommand(request));
                case "restore" -> JsonParser.parseString(handleRestoreCommand(request));
                case "dump" -> JsonParser.parseString(handleDumpCommand());
                case "robots" -> JsonParser.parseString(handleRobotsCommand());
                default -> ServerErrorHandler.handleInvalidCommand(new IllegalArgumentException("Unsupported command: " + command));
            };
        } catch (Exception e) {
            return ServerErrorHandler.handleGeneralError(e);
        }
    }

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
            kotlin.Pair<World, JsonObject> restoredWorld = worldDatabaseManager.loadWorld(worldName);
            if (restoredWorld == null) {
                return ServerErrorHandler.handleInvalidCommand(new IllegalArgumentException("World '" + worldName + "' not found")).toString();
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
        for (Obstacle obstacle : world.getObstacleList()) {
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