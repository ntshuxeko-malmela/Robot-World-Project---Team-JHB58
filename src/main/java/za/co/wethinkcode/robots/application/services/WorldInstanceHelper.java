package za.co.wethinkcode.robots.application.services;

import za.co.wethinkcode.robots.infrastructure.config.Config;
import za.co.wethinkcode.robots.domain.maze.Maze;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.presentation.server.console.MultiServers;
import za.co.wethinkcode.robots.domain.world.World;

public class WorldInstanceHelper {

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
            }catch (NumberFormatException e) {
                System.err.println("Invalid obstacle coordinates: " + command.getObstacle());
            }
        }
        return world;
    }
}
