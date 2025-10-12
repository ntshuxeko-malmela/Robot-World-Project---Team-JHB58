package za.co.wethinkcode.robots.presentation.server.console;

import com.google.gson.JsonObject;
import kotlin.Pair;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.infrastructure.persistence.WorldDatabaseManager;

/**
 * Handles console commands for managing the robot world.
 * <p>
 * Supports commands like save, restore, dump, and quit.
 */
public class ConsoleCommandHandler {

    private final World world;
    private final WorldDatabaseManager worldDatabaseManager;

    /**
     * Creates a ConsoleCommandHandler with the given World and WorldDatabaseManager.
     *
     * @param world The World instance to manage.
     * @param worldDatabaseManager The database manager for saving and loading worlds.
     */
    public ConsoleCommandHandler(World world, WorldDatabaseManager worldDatabaseManager) {
        this.world = world;
        this.worldDatabaseManager = worldDatabaseManager;
    }

    /**
     * Processes a console command string and returns a formatted response.
     *
     * @param command The console command to process.
     * @return A formatted response string, either success or error.
     */
    public String processConsoleCommand(String command) {
        if (command == null || command.trim().isEmpty()) {
            return ConsoleDisplayFormatter.formatError("Console command cannot be empty");
        }

        String[] parts = command.trim().toLowerCase().split(" ");
        String cmd = parts[0];

        try {
            switch (cmd) {
                case "save":
                    return handleSaveCommand(parts);
                case "restore":
                    return handleRestoreCommand(parts);
                case "quit":
                    return handleQuitCommand();
                case "dump":
                    return handleDumpCommand();
                default:
                    return ConsoleDisplayFormatter.formatError("Unknown console command: " + cmd);
            }
        } catch (Exception e) {
            return ConsoleDisplayFormatter.formatError("Error processing command: " + e.getMessage());
        }
    }

    /**
     * Handles the "save" command to save the current world state.
     *
     * @param parts The command split into parts.
     * @return Formatted success or error message.
     */
    private String handleSaveCommand(String[] parts) {
        if (parts.length != 2) {
            return ConsoleDisplayFormatter.formatError("Save command requires: save <world_name>");
        }
        String worldName = parts[1];
        try {
            worldDatabaseManager.saveWorld(world, worldName);
            return ConsoleDisplayFormatter.formatSuccess("World '" + worldName + "' saved successfully");
        } catch (Exception e) {
            return ConsoleDisplayFormatter.formatError("Failed to save world: " + e.getMessage());
        }
    }

    /**
     * Handles the "restore" command to load a world state from the database.
     *
     * @param parts The command split into parts.
     * @return Formatted success or error message.
     */
    private String handleRestoreCommand(String[] parts) {
        if (parts.length != 2) {
            return ConsoleDisplayFormatter.formatError("Restore command requires: restore <world_name>");
        }
        String worldName = parts[1];
        try {
            Pair<World, JsonObject> loadedWorld = worldDatabaseManager.loadWorld(worldName);
            if (loadedWorld == null) {
                return ConsoleDisplayFormatter.formatError("World '" + worldName + "' not found");
            }
            return ConsoleDisplayFormatter.formatSuccess("World '" + worldName + "' restored successfully");
        } catch (Exception e) {
            return ConsoleDisplayFormatter.formatError("Failed to restore world: " + e.getMessage());
        }
    }

    /**
     * Handles the "quit" command to indicate server shutdown.
     *
     * @return Formatted message indicating server shutdown.
     */
    private String handleQuitCommand() {
        return ConsoleDisplayFormatter.formatSuccess("Server shutting down");
    }

    /**
     * Handles the "dump" command to display the current state of the world.
     *
     * @return Formatted string with details of robots, obstacles, and world dimensions.
     */
    private String handleDumpCommand() {
        StringBuilder output = new StringBuilder();
        output.append("World State:\n");

        // The BOTTOM_RIGHT coordinate defines the max X and Y values of the world.
        int width = world.getBOTTOM_RIGHT().getX() + 1;
        int height = world.getBOTTOM_RIGHT().getY() + 1;

        output.append("Dimensions: ").append(width).append("x").append(height).append("\n");

        // List all robots in the world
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

        // List all obstacles in the world
        output.append("Obstacles:\n");
        for (Obstacle obstacle : world.getObstacles()) {
            output.append("  - ").append(obstacle.getType())
                    .append(" at ").append(obstacle.getTopLeft())
                    .append(" to ").append(obstacle.getBottomRight()).append("\n");
        }

        return ConsoleDisplayFormatter.formatSuccess(output.toString());
    }
}
