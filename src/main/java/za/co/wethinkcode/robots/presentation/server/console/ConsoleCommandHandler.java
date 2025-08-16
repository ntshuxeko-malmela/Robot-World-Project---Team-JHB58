package za.co.wethinkcode.robots.presentation.server.console;

import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.infrastructure.persistence.WorldDatabaseManager;
import za.co.wethinkcode.robots.infrastructure.persistence.PersistenceExceptionHandler;

import java.sql.SQLException;

public class ConsoleCommandHandler {

    private final World world;
    private final WorldDatabaseManager worldDatabaseManager;

    public ConsoleCommandHandler(World world, WorldDatabaseManager worldDatabaseManager) {
        this.world = world;
        this.worldDatabaseManager = worldDatabaseManager;
    }

    /**
     * Processes console commands.
     * @param command The console command string.
     * @return The formatted response string.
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

    private String handleSaveCommand(String[] parts) {
        if (parts.length != 2) {
            return ConsoleDisplayFormatter.formatError("Save command requires: save <world_name>");
        }
        String worldName = parts[1];
        try {
            worldDatabaseManager.saveWorld(world, worldName);
            return ConsoleDisplayFormatter.formatSuccess("World '" + worldName + "' saved successfully");
        } catch (PersistenceExceptionHandler.PersistenceException e) {
            return ConsoleDisplayFormatter.formatError("Failed to save world: " + e.getMessage());
        }
    }

    private String handleRestoreCommand(String[] parts) {
        if (parts.length != 2) {
            return ConsoleDisplayFormatter.formatError("Restore command requires: restore <world_name>");
        }
        String worldName = parts[1];
        try {
            World loadedWorld = worldDatabaseManager.restoreWorld(worldDatabaseManager.getConnection(), worldName);
            if (loadedWorld == null) {
                return ConsoleDisplayFormatter.formatError("World '" + worldName + "' not found");
            }
            return ConsoleDisplayFormatter.formatSuccess("World '" + worldName + "' restored successfully");
        } catch (PersistenceExceptionHandler.PersistenceException e) {
            return ConsoleDisplayFormatter.formatError("Failed to restore world: " + e.getMessage());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private String handleQuitCommand() {
        return ConsoleDisplayFormatter.formatSuccess("Server shutting down");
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
        return ConsoleDisplayFormatter.formatSuccess(output.toString());
    }
}