package za.co.wethinkcode.robots.domain.world;

import za.co.wethinkcode.robots.domain.model.OperationalStatus;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.domain.model.UpdateResponse;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.domain.maze.Maze;
import za.co.wethinkcode.robots.domain.robot.Robot;
import java.util.ArrayList;
import java.util.List;
import static za.co.wethinkcode.robots.domain.model.UpdateResponse.*;

/**
 * The World class represents the game world where robots and obstacles exist.
 * It contains methods to manage robots, check positions, and update their states.
 */
public class World {
    private final Position TOP_LEFT;
    private final Position BOTTOM_RIGHT;
    private final Maze maze;
    private final List<Robot> robots;
    private Robot currentRobot;
    private final List<Obstacle> obstacleList;
    private int MAX_ROBOTS;
    public int worldheight;
    public int worldwidth;

    public Position getTOP_LEFT() {
        return TOP_LEFT;
    }

    public int getWorldheight() {
        return worldheight;
    }

    public int getWorldwidth() {
        return worldwidth;
    }

    public Position getBOTTOM_RIGHT() {
        return BOTTOM_RIGHT;
    }

    /**
     * Gets the maze object.
     *
     * @return The maze object.
     */
    public Maze getMaze() {
        return maze;
    }

    /**
     * Constructor for the World class with custom maze configuration.
     * Initializes the maze with the provided configuration and sets the boundaries of the world.
     * @param mazeConfig The maze configuration string (empty string uses config file)
     */
    public World(String mazeConfig, int HEIGHT, int WIDTH) {
        this.worldheight = HEIGHT;
        this.worldwidth = WIDTH;
        this.maze = new Maze(mazeConfig);
        this.TOP_LEFT = new Position(0, 0);
        this.BOTTOM_RIGHT = new Position(HEIGHT - 1, WIDTH - 1);
        this.MAX_ROBOTS = HEIGHT * WIDTH;
        this.obstacleList = maze.getObstacles();
        this.robots = new ArrayList<>();
    }

    /**
     * Sets the current robot by its name.
     * @param name The name of the robot to set as current.
     */
    public void setCurrentRobotByName(String name) {
        for (Robot robot : robots) {
            if (robot.getName().equals(name)) {
                currentRobot = robot;
                break;
            }
        }
    }

    /**
     * Sets the current robot directly.
     * @param robot The robot to set as current.
     */
    public void setCurrentRobot(Robot robot) {
        currentRobot = robot;
    }

    /**
     * Returns the list of obstacles in the maze.
     * @return A list of obstacles.
     */
    public List<Obstacle> getObstacles() {
        return maze.getObstacles();
    }

    /**
     * Returns the current robot.
     * @return The current robot.
     */
    public Robot getCurrentRobot() {
        return currentRobot;
    }

    /**
     * Returns the list of robots in the world.
     * @return A list of robots.
     */
    public List<Robot> getBots() {
        return robots;
    }

    /**
     * Adds a robot to the world.
     * @param robot The robot to add.
     */
    public void addRobot(Robot robot) {
        robots.add(robot);
    }

    /**
     * Checks if a new position is allowed based on the current robot's position and obstacles.
     * @param newPosition The new position to check.
     * @return true if the new position is allowed, false otherwise.
     */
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

    public List<Obstacle> getObstacleList() {
        return obstacleList;
    }

    private boolean isObstacleBlocking(Position newPosition) {
        for (Obstacle obstacle : obstacleList) {
            if (isBlockingObstacle(obstacle, newPosition))
                return true;
        }
        return false;
    }

    private boolean isBlockingObstacle(Obstacle obstacle,Position newPosition) {
        return (obstacle.blocksPosition(newPosition) || obstacle.blocksPath(currentRobot.getPosition(), newPosition)) && obstacle.getType() != ObstacleType.BOTTOMLESS_PIT;
    }

    /**
     * Checks if a new position is allowed for launching based on the current robot's positions and obstacles.
     * @param newPosition The new position to check.
     * @return true if the new position is allowed, false otherwise.
     */
    public boolean isLaunchAllowed(Position newPosition) {
        if (isWorldFull()) {
            return false;
        }
        if (isPositionOccupiedByRobot(newPosition)) {
            return false;
        }
        if (isObstacleBlockingByObstacle(newPosition)) {
            return false;
        }
        return true;
    }

    private boolean isWorldFull() {
        return robots.size() >= MAX_ROBOTS;
    }

    private boolean isPositionOccupiedByRobot(Position newPosition) {
        for (Robot robot : robots) {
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

    /**
     * checks if robot can move from current position to the new without being obstructed
     * @param newPos - new position that the bot is attempting to move to
     * @return boolean that states if bot can move or not.
     */
    public boolean isMovementObstructed(Position newPos) {
        for (Obstacle o : obstacleList) {
            if (o.getType() == ObstacleType.MOUNTAIN) {
                if (o.blocksPosition(newPos)) {
                    return true; // Blocked by mountain
                }
            }
        }
        return false; // Not obstructed
    }

    /**
     * Updates the position of the current robot based on the number of steps.
     * @param nrSteps The number of steps to move.
     * @return An UpdateResponse indicating the result of the update.
     */
    public UpdateResponse updatePosition(int nrSteps) {
        Position oldPos = getCurrentRobot().getPosition();
        Position pos = oldPos.newPos(currentRobot.getCurrentDirection(), nrSteps);
        for (Obstacle o : getObstacles()) {
            if (isBlockedByBottomlessPit(oldPos, pos, o)) {
                getCurrentRobot().setPosition(pos);
                getCurrentRobot().setStatus(OperationalStatus.DEAD);
                return UpdateResponse.DIED_FELL_IN_PIT;
            }
        }
        if (isPositionValid(pos)) {
            getCurrentRobot().setPosition(pos);
            return SUCCESS;
        } else if (!pos.isIn(TOP_LEFT, BOTTOM_RIGHT)) {
            getCurrentRobot().setPosition(pos);
            getCurrentRobot().setStatus(OperationalStatus.DEAD);
            return FAILURE_OUT_OF_BOUNDS;
        }
        return FAILURE_OBSTRUCTED;
    }

    private boolean isPositionValid(Position pos) {
        return isInValidAreaAndAllowed(pos);
    }

    private boolean isInValidAreaAndAllowed(Position pos) {
        return pos.isIn(TOP_LEFT, BOTTOM_RIGHT) && isNewPositionAllowed(pos);
    }

    private boolean isBlockedByBottomlessPit(Position oldPos, Position pos, Obstacle obstacle) {
        return obstacle.getType() == ObstacleType.BOTTOMLESS_PIT && (obstacle.blocksPosition(pos) || obstacle.blocksPath(oldPos, pos));
    }

    /**
     * deletes robots with a DEAD status
     */
    public void deleteDeadBots() {
        robots.removeIf(r -> r.getStatus() == OperationalStatus.DEAD);
    }

    /**
     * Returns the maze object.
     * @return The maze object.
     */
    public List<Robot> getRobots() {
        return robots;
    }
}


