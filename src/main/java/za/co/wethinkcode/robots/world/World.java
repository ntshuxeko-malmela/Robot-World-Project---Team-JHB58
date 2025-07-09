package za.co.wethinkcode.robots.world;

import za.co.wethinkcode.robots.OperationalStatus;
import za.co.wethinkcode.robots.Position;
import za.co.wethinkcode.robots.UpdateResponse;
import za.co.wethinkcode.robots.maze.Maze;
import za.co.wethinkcode.robots.obstacle.*;
import za.co.wethinkcode.robots.robot.Robot;
import java.util.ArrayList;
import java.util.List;

import static za.co.wethinkcode.robots.Direction.*;
import static za.co.wethinkcode.robots.config.Config.*;
import static za.co.wethinkcode.robots.UpdateResponse.*;

public class World {

    private final Position TOP_LEFT;
    private final Position BOTTOM_RIGHT;
    private final Maze maze;
    private final List<Robot> robots;
    private Robot currentRobot;
    private final List<Obstacle> obstacleList;
    private WorldGUI gui;
    private final boolean GUI;
    private static final int MAX_ROBOTS = WIDTH * HEIGHT;

    public WorldGUI getGui() {
        return gui;
    }

    public void setGui(WorldGUI gui) {
        this.gui = gui;
    }

    public Position getTOP_LEFT() {
        return TOP_LEFT;
    }

    public Position getBOTTOM_RIGHT() {
        return BOTTOM_RIGHT;
    }

    public Maze getMaze() {
        return maze;
    }

    public World(boolean GUI) {
        this.maze = new Maze("");
        this.TOP_LEFT = new Position(0, 0);
        this.BOTTOM_RIGHT = new Position(HEIGHT - 1, WIDTH - 1);
        obstacleList = maze.getObstacles();
        this.GUI = GUI;
        robots = new ArrayList<>();
        if (GUI) gui = new WorldGUI(this);
    }

    public void setCurrentRobotByName(String name) {
        for (Robot robot : robots) {
            if (robot.getName().equals(name)) {
                currentRobot = robot;
                break;
            }
        }
    }

    public void setCurrentRobot(Robot robot) {
        currentRobot = robot;
    }

    public List<Obstacle> getObstacles() {
        return maze.getObstacles();
    }

    public Robot getCurrentRobot() {
        return currentRobot;
    }

    public List<Robot> getBots() {
        return robots;
    }

    public void addRobot(Robot robot) {
        robots.add(robot);
        if (GUI) gui.update();
    }

    public boolean isNewPositionAllowed(Position newPosition) {
        if (!newPosition.isIn(TOP_LEFT, BOTTOM_RIGHT)) return false;
        if (isOccupiedByOtherRobot(newPosition)) return false;
        if (isObstacleBlocking(newPosition)) return false;
        return true;
    }

    private boolean isOccupiedByOtherRobot(Position newPosition) {
        for (Robot robot : robots) {
            if (robot.getName().equals(currentRobot.getName())) continue;
            if (robot.getPosition().equals(newPosition)) return true;
        }
        return false;
    }

    private boolean isObstacleBlocking(Position newPosition) {
        for (Obstacle obstacle : obstacleList) {
            if ((obstacle.blocksPosition(newPosition) || obstacle.blocksPath(currentRobot.getPosition(), newPosition))
                    && obstacle.getType() != ObstacleType.BOTTOMLESS_PIT) return true;
        }
        return false;
    }

    public boolean isLaunchAllowed(Position newPosition) {
        if (isWorldFull()) return false;
        if (isPositionOccupiedByRobot(newPosition)) return false;
        if (isObstacleBlockingByObstacle(newPosition)) return false;
        return true;
    }

    private boolean isWorldFull() {
        return robots.size() >= MAX_ROBOTS;
    }

    private boolean isPositionOccupiedByRobot(Position newPosition) {
        for (Robot robot : robots) {
            if (currentRobot != null && robot.getName().equals(currentRobot.getName())) continue;
            if (robot.getPosition().equals(newPosition)) return true;
        }
        return false;
    }

    private boolean isObstacleBlockingByObstacle(Position newPosition) {
        for (Obstacle obstacle : obstacleList) {
            if (obstacle.blocksPosition(newPosition)) return true;
        }
        return false;
    }

    public boolean isMovementObstructed(Position newPos) {
        for (Obstacle o : obstacleList) {
            if (o.getType() == ObstacleType.MOUNTAIN) {
                if (o.blocksPosition(newPos)) {
                    return true;
                }
            }
        }
        return false;
    }

    public UpdateResponse updatePosition(int nrSteps) {
        Position oldPos = getCurrentRobot().getPosition();
        Position pos = oldPos.newPos(currentRobot.getCurrentDirection(), nrSteps);

        if (isPositionValid(oldPos, pos)) {
            getCurrentRobot().setPosition(pos);
            if (GUI) gui.update();
            return SUCCESS;
        } else if (!pos.isIn(TOP_LEFT, BOTTOM_RIGHT)) {
            getCurrentRobot().setPosition(pos);
            if (GUI) gui.update();
            return FAILURE_OUT_OF_BOUNDS;
        }

        if (GUI) gui.update();
        return FAILURE_OBSTRUCTED;
    }

    private boolean isPositionValid(Position oldPos, Position pos) {
        if (isInValidAreaAndAllowed(oldPos, pos)) return !handleObstaclesAndCheckBlocked(oldPos, pos);
        return false;
    }

    private boolean isInValidAreaAndAllowed(Position oldPos, Position pos) {
        return pos.isIn(TOP_LEFT, BOTTOM_RIGHT) && isNewPositionAllowed(pos);
    }

    private boolean handleObstaclesAndCheckBlocked(Position oldPos, Position pos) {
        for (Obstacle o : getObstacles()) {
            if (isBlockedByBottomlessPit(oldPos, pos, o)) {
                getCurrentRobot().setStatus(OperationalStatus.DEAD);
                if (GUI) gui.update();
                return true;
            }
        }
        return false;
    }

    private boolean isBlockedByBottomlessPit(Position oldPos, Position pos, Obstacle obstacle) {
        return obstacle.getType() == ObstacleType.BOTTOMLESS_PIT &&
                (obstacle.blocksPosition(pos) || obstacle.blocksPath(oldPos, pos));
    }

    public void deleteDeadBots() {
        robots.removeIf(r -> r.getStatus() == OperationalStatus.DEAD);
        if (GUI) gui.update();
    }

    public List<Robot> getRobots() {
        return robots;
    }
}
