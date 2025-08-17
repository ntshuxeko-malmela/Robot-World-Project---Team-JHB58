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
                Obstacle obstacle = parseObstacle(o);
                obstacleList.add(obstacle);
            }
        } catch (Exception e) {
            System.out.println("Cannot get Obstacles from Config " + e.getMessage());
            obstacleList = new ArrayList<>();
        }
    }

    private Obstacle parseObstacle(String obstacleString) {
        String oType = obstacleString.split("-")[0];
        String[] parts = obstacleString.split("-")[1].split(":");
        int topLeftX = Integer.parseInt(parts[0].split(",")[0]);
        int topLeftY = Integer.parseInt(parts[0].split(",")[1]);
        int bottomRightX = Integer.parseInt(parts[1].split(",")[0]);
        int bottomRightY = Integer.parseInt(parts[1].split(",")[1]);
        ObstacleType type = getObstacleType(oType);

        return new Obstacle(topLeftX, topLeftY, bottomRightX, bottomRightY, type);
    }

    private ObstacleType getObstacleType(String oType) {
        return switch (oType) {
            case "BP" -> ObstacleType.BOTTOMLESS_PIT;
            case "M" -> ObstacleType.MOUNTAIN;
            case "L" -> ObstacleType.LAKE;
            default -> throw new IllegalStateException("Unexpected value: " + oType);
        };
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
        Obstacle obstacle = parseObstacle(obstacleString);
        obstacleList.add(obstacle);
    }

    public int getWidth() {
        return za.co.wethinkcode.robots.infrastructure.config.Config.WIDTH;
    }
    public int getHeight() {
        return za.co.wethinkcode.robots.infrastructure.config.Config.HEIGHT;
    }
}