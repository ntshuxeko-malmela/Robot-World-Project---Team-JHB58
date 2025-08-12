package za.co.wethinkcode.robots.domain.maze;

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
     * Default constructor for the Maze class.
     * Initializes the obstacle list.
     */

    public Maze(String mazeConfig){
        this.obstacleList = new ArrayList<>();
    }

    /**
     * Constructor for the Maze class.
     * It loads the configuration and initializes the maze with obstacles based on the configuration.
     */
    public Maze(String mode,String defaultMode,int worldWidth, int worldHeight){
        if (mode == null || mode.isEmpty()) {
            mode = defaultMode;
        }
        if (mode.equals("Random")){
            Random r = new Random();
            randomize(r.nextInt(2,6),worldWidth,worldHeight);
        } else if (isInt(mode)) {
            randomize(Integer.parseInt(mode),worldWidth,worldHeight);
        } else if (mode.contains(",")) {
            try {
                String [] obs = mode.split(" ");
                String [] parts;
                for(String o : obs){
                    String oType = o.split("-")[0];
                    parts = o.split("-")[1].split(":");
                    int topLeftX = Integer.parseInt(parts[0].split(",")[0]);
                    int topLeftY = Integer.parseInt(parts[0].split(",")[1]);
                    int bottomRightX = Integer.parseInt(parts[1].split(",")[0]);
                    int bottomRightY = Integer.parseInt(parts[1].split(",")[1]);
                    ObstacleType type = switch (oType){
                        case "BP"-> ObstacleType.BOTTOMLESS_PIT;
                        case "M"-> ObstacleType.MOUNTAIN;
                        case "L"-> ObstacleType.LAKE;
                        default -> throw new IllegalStateException("Unexpected value: " + oType);
                    };

                    obstacleList.add(new Obstacle(topLeftX,topLeftY,bottomRightX,bottomRightY,type));
                }
            }catch (Exception e){
                obstacleList = new ArrayList<>();
            }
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
    private void randomize(int n,int worldwidth,int worldheight){
        Random r = new Random();
        Obstacle newObstacle;

        int minX = -(worldwidth/2) + 2;
        int maxX = (worldwidth/2) - 2;
        int minY = -(worldheight/2) + 2;
        int maxY = (worldheight/2) - 2;

        for (int i = 0;i<n;i++){
            while(true){
                int topLeftX = r.nextInt(minX,maxX);
                int topLeftY = r.nextInt(minY,maxY);
                ObstacleType type = ObstacleType.values()[r.nextInt(0,3)];
                int size = r.nextInt(2,Math.min(10,Math.min(worldwidth/10,worldheight/10)));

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

    public List<Obstacle> getObstacleList() {
        return obstacleList;
    }
}