package za.co.wethinkcode.robots.application.services;

import za.co.wethinkcode.robots.infrastructure.config.Config;
import za.co.wethinkcode.robots.domain.maze.Maze;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.presentation.server.console.MultiServers;
import za.co.wethinkcode.robots.domain.world.World;

/**
 * A utility class responsible for creating and configuring instances of {@link World}.
 * <p>
 * This helper sets up the world configuration (e.g., whether it uses obstacles)
 * and populates it with initial obstacles from the provided command input.
 */
public class WorldInstanceHelper {

    /**
     * Creates and configures a new {@link World} instance based on configuration
     * and command-line input from the {@link MultiServers} object.
     * <p>
     * It reads the obstacle mode from {@link Config#OBSTACLE_MODE} and converts it
     * into the correct {@link World} constructor parameter (boolean-based).
     * <p>
     * If the user specifies obstacle coordinates in the command, they are parsed
     * and added to the {@link Maze} as new {@link Obstacle} instances.
     *
     * @param command The {@link MultiServers} instance containing user-specified obstacle data
     * @param maze    The {@link Maze} instance where obstacles will be stored
     * @param type    The {@link ObstacleType} for any added obstacles
     * @return A fully configured {@link World} instance
     */
    public static World createInstance(MultiServers command, Maze maze, ObstacleType type) {
        String mazeConfig = Config.OBSTACLE_MODE;

        // Convert the string-based config to a boolean flag
        // true  → world includes obstacles (non-empty)
        // false → world starts empty
        boolean hasObstacles = !"empty".equalsIgnoreCase(mazeConfig);

        // Create a new world using the boolean constructor
        World world = new World(hasObstacles);

        // Add custom obstacle from command if provided
        if (command != null && command.getObstacle() != null && !command.getObstacle().equalsIgnoreCase("none")) {
            try {
                String[] coordinates = command.getObstacle().split(",");
                if (coordinates.length == 2) {
                    int topCoordX = Integer.parseInt(coordinates[0].trim());
                    int topCoordY = Integer.parseInt(coordinates[1].trim());

                    // Same start and end point (for a simple point obstacle)
                    int botCoordX = topCoordX;
                    int botCoordY = topCoordY;

                    maze.getObstacles().add(new Obstacle(topCoordX, topCoordY, botCoordX, botCoordY, type));
                }
            } catch (NumberFormatException e) {
                System.err.println("[WorldInstanceHelper] Invalid obstacle coordinates: " + command.getObstacle());
            }
        }

        return world;
    }
}
