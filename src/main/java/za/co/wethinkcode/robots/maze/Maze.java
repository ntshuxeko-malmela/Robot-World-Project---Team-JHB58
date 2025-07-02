package za.co.wethinkcode.robots.maze;
import za.co.wethinkcode.robots.config.Config;

import za.co.wethinkcode.robots.obstacle.Obstacle;
import za.co.wethinkcode.robots.obstacle.ObstacleType;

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
    public Maze(String mode){
        if (mode.isEmpty()) {
            Config.loadConfig("config.properties");
            mode = Config.OBSTACLE_MODE;
        }
        if (mode.equals("Random")){
            Random r = new Random();
            randomize(r.nextInt(2,6));
        } else if (isInt(mode)) {
            randomize(Integer.parseInt(mode));
        } else if (mode.contains(",")) {
            Config.OBSTACLE_MODE = mode;
        }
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
        Config.loadConfig("config.properties");
        Random r = new Random();
        Obstacle newObstacle;
        for (int i = 0;i<n;i++){
            while(true){
                int topLeftX = r.nextInt(1,Config.WIDTH-1);
                int topLeftY = r.nextInt(1,Config.WIDTH-1);
                ObstacleType type = ObstacleType.values()[r.nextInt(0,3)];
                int size = r.nextInt(2,10);

                newObstacle = new Obstacle(topLeftX,topLeftY,size,type);
                boolean canAdd = true;
                for(Obstacle o : obstacleList){
                    if(o.isOverlapping(newObstacle)){
                        canAdd = false;
                    }
                }
                if(canAdd){
                    break;
                }
            }
            obstacleList.add(newObstacle);
        }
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
}