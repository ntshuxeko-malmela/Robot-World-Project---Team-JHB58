package za.co.wethinkcode.robots.application.services;

import za.co.wethinkcode.robots.infrastructure.config.Config;
import za.co.wethinkcode.robots.domain.maze.Maze;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.presentation.server.console.MultiServers;
import za.co.wethinkcode.robots.domain.world.World;

/**
 * A utility class for creating and configuring World instances.
 * Provides helper methods to initialize world instances with proper configuration
 * and obstacles based on input parameters.
 */
public class WorldInstanceHelper {

    /**
     * Creates and configures a new World instance based on the provided parameters.
     * <p>
     * This method:
     * - Determines whether to enable GUI based on environment
     * - Configures the world with the specified obstacle mode
     * - Adds obstacles to the maze if specified in the command
     *
     * @param command The MultiServers command containing obstacle configuration
     * @param maze The maze instance to which obstacles will be added
     * @param type The type of obstacle to create if coordinates are provided
     * @return A fully configured World instance
     *
     * @throws NumberFormatException if obstacle coordinates are malformed
     */
    public static World createInstance(MultiServers command, Maze maze, ObstacleType type) {
        String mazeConfig = Config.OBSTACLE_MODE;
        // Disable GUI in headless environments or test mode
        boolean enableGUI = !java.awt.GraphicsEnvironment.isHeadless() &&
                !Boolean.parseBoolean(System.getProperty("test.mode", "false"));
        World world = new World(enableGUI, mazeConfig);

        if (!command.getObstacle().equalsIgnoreCase("none")) {
            try {
                String[] coordinates = command.getObstacle().split(",");
                if (coordinates.length == 2) {
                    int topCoordX = Integer.parseInt(coordinates[0]);
                    int topCoordY = Integer.parseInt(coordinates[1]);
                    int botCoordX = topCoordX;
                    int botCoordY = topCoordY;

                    maze.getObstacleList().add(new Obstacle(topCoordX, topCoordY, botCoordX, botCoordY, type));
                }
            } catch (NumberFormatException e) {
                System.err.println("Invalid obstacle coordinates: " + command.getObstacle());
            }
        }
        return world;
    }
}