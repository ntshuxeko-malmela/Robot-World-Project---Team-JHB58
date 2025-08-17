package za.co.wethinkcode.robots.domain.maze;
import za.co.wethinkcode.robots.infrastructure.config.Config;

import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The Maze class represents a maze with obstacles.
 * It contains a list of obstacles and provides methods to access them.
 */
public class Maze {

    private List<Obstacle> obstacleList = new ArrayList<>();

    /**
     * Constructor for the Maze class.
     * It loads the configuration and initializes the maze with obstacles based on the configuration.
     */
    public Maze(String mode) {
        if (mode.isEmpty()) {
            loadDefaultConfig();
            mode = Config.OBSTACLE_MODE;
        }
        if (mode.equals("Random")) {
            handleRandomMode();
        } else if (isInt(mode)) {
            handleIntMode(mode);
        } else if (mode.contains(",")) {
            handleObstaclesMode(mode);
        }
    }

    private void loadDefaultConfig() {
        Config.loadConfig("config.json");
    }

    private void handleRandomMode() {
        Random r = new Random();
        randomize(r.nextInt(2, 6));
    }

    private void handleIntMode(String mode) {
        randomize(Integer.parseInt(mode));
    }

    private void handleObstaclesMode(String mode) {
        try {
            String[] obs = mode.split(" ");
            for (String o : obs) {
                Obstacle obstacle = parseObstacleTestFormat(o);
                obstacleList.add(obstacle);
            }
        } catch (Exception e) {
            System.out.println("Cannot get Obstacles from Config " + e.getMessage());
            obstacleList = new ArrayList<>();
        }
    }

    // Support the test's format: TYPE,<topLeftX>,<topLeftY>,<bottomRightX>,<bottomRightY>
    private Obstacle parseObstacleTestFormat(String obstacleString) {
        String[] parts = obstacleString.split(",");
        String typeStr = parts[0].trim();
        int topLeftX = Integer.parseInt(parts[1].trim());
        int topLeftY = Integer.parseInt(parts[2].trim());
        int bottomRightX = Integer.parseInt(parts[3].trim());
        int bottomRightY = Integer.parseInt(parts[4].trim());
        ObstacleType type = switch (typeStr) {
            case "MOUNTAIN" -> ObstacleType.MOUNTAIN;
            case "LAKE" -> ObstacleType.LAKE;
            case "BOTTOMLESS_PIT" -> ObstacleType.BOTTOMLESS_PIT;
            default -> throw new IllegalStateException("Unexpected value: " + typeStr);
        };
        return new Obstacle(topLeftX, topLeftY, bottomRightX, bottomRightY, type);
    }


    /**
     * Gets the list of obstacles in the maze.
     * @return The list of obstacles.
     */
    public List<Obstacle> getObstacles() {
        return obstacleList;
    }

    /**
     * @param n The number of random obstacles to be generated.
     * adds "n" random types of obstacles in the maze
     */
    private void randomize(int n){
        Config.loadConfig("config.json");
        Random r = new Random();
        Obstacle newObstacle;
        for (int i = 0; i < n; i++){
            newObstacle = generateNonOverlappingObstacle(r);
            obstacleList.add(newObstacle);
        }
    }

    private Obstacle generateNonOverlappingObstacle(Random r) {
        while(true){
            int topLeftX = r.nextInt(1, Config.WIDTH - 1);
            int topLeftY = r.nextInt(1, Config.WIDTH - 1);
            ObstacleType type = ObstacleType.values()[r.nextInt(0, 3)];
            int size = r.nextInt(2, 10);
            int bottomRightX = topLeftX + size;
            int bottomRightY = topLeftY + size;
            Obstacle newObstacle = new Obstacle(topLeftX, topLeftY, bottomRightX, bottomRightY, type);
            if(canAddObstacle(newObstacle)){
                return newObstacle;
            }
        }
    }

    private boolean canAddObstacle(Obstacle newObstacle) {
        for(Obstacle o : obstacleList){
            if(o.isOverlapping(newObstacle)){
                return false;
            }
        }
        return true;
    }

    /**
     * Checks if a string can be parsed as an integer.
     * @param n The string to check.
     * @return true if the string can be parsed as an integer, false otherwise.
     */
    private boolean isInt(String n){
        try{
            int num = Integer.parseInt(n);
            return true;
        }catch (Exception e){
            return false;
        }
    }

    public List<Obstacle> getObstacleList() {
        return obstacleList;
    }

    public void addObstacle(String obstacleString) {
        Obstacle obstacle = parseObstacleTestFormat(obstacleString);
        obstacleList.add(obstacle);
    }

    public int getWidth() {
        return za.co.wethinkcode.robots.infrastructure.config.Config.WIDTH;
    }
    public int getHeight() {
        return za.co.wethinkcode.robots.infrastructure.config.Config.HEIGHT;
    }
}