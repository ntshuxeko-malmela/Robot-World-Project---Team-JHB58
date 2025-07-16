package za.co.wethinkcode.robots.server;

import za.co.wethinkcode.robots.maze.Maze;
import za.co.wethinkcode.robots.obstacle.Obstacle;
import za.co.wethinkcode.robots.obstacle.ObstacleType;
import za.co.wethinkcode.robots.world.World;

public class WorldInstanceHelper {

    public static World createInstance(MultiServers command, Maze maze, ObstacleType type) {
        World world = new World(true);

        if (command.getSize() > 1 & !command.getObstacle().equalsIgnoreCase("none")) {
            world.setWorldSize(command.getSize());
            String[] coordinates = command.getObstacle().split(",");
            int topCoordX = Integer.parseInt(coordinates[0]);
            int topCoordY = Integer.parseInt(coordinates[1]);
            int botCoordX = topCoordX;
            int botCoordY = topCoordY;

            maze.getObstacleList().add(new Obstacle(topCoordX, topCoordY, botCoordX, botCoordY, type));
            world.getMaze();
        }
//        return args.length > 0 ? new World(false) : new World(true);
        return world;
    }
}
