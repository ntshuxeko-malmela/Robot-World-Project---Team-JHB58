package za.co.wethinkcode.robots.presentation.model;

import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.robot.Robot;
import java.util.List;

public class WorldDisplayModel {
    private final int width;
    private final int height;
    private final List<Robot> robots;
    private final List<Obstacle> obstacles;

    public WorldDisplayModel(int width,int height, List<Robot> robots, List<Obstacle> obstacles){
        this.width = width;
        this.height = height;
        this.robots = robots;
        this.obstacles = obstacles;
    }

    public int getWidth(){
        return width;
    }

    public int getHeight() {
        return height;
    }

    public List<Robot> getRobots() {
        return robots;
    }

    public List<Obstacle> getObstacles() {
        return obstacles;
    }
}
