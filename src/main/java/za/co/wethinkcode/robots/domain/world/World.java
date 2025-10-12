package za.co.wethinkcode.robots.domain.world;

import jakarta.persistence.*;
import za.co.wethinkcode.robots.domain.model.*;
import za.co.wethinkcode.robots.domain.obstacle.*;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.presentation.gui.WorldGUI;
import za.co.wethinkcode.robots.infrastructure.config.Config;
import za.co.wethinkcode.robots.domain.maze.Maze;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static za.co.wethinkcode.robots.domain.model.UpdateResponse.*;

/**
 * Represents the game world where robots and obstacles exist.
 * Handles robot management, movement, collisions, and optional GUI updates.
 */
@Entity
@Table(name = "worlds")
public class World {

    /** Primary key for JPA persistence */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** Optional name for the world */
    @Column(name = "name")
    private String name;

    /** List of robots in the world */
    @OneToMany(mappedBy = "world", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Robot> robots = new ArrayList<>();

    /** List of obstacles in the world */
    @OneToMany(mappedBy = "world", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Obstacle> obstacleList = new ArrayList<>();

    /** The maze that generates obstacles */
    @Transient
    private Maze maze;

    /** The robot currently active in the world */
    @Transient
    private Robot currentRobot;

    /** Top-left boundary of the world */
    @Transient
    private final Position TOP_LEFT;

    /** Bottom-right boundary of the world */
    @Transient
    private final Position BOTTOM_RIGHT;

    /** Optional GUI for the world */
    @Transient
    private WorldGUI gui;

    /** Whether to enable GUI */
    @Transient
    private final boolean GUI;

    /**
     * Constructor to create a world.
     * @param GUI Whether the GUI should be enabled
     */
    public World(boolean GUI) {
        if (Config.WIDTH <= 0) Config.WIDTH = 20;
        if (Config.HEIGHT <= 0) Config.HEIGHT = 20;

        this.TOP_LEFT = new Position(0, 0);
        this.BOTTOM_RIGHT = new Position(Config.WIDTH - 1, Config.HEIGHT - 1);

        this.maze = new Maze("");
        this.obstacleList.addAll(maze.getObstacles());

        this.robots = new ArrayList<>();
        this.GUI = GUI;

        if (GUI) this.gui = new WorldGUI(this);
    }

    /** Default constructor required by JPA */
    public World() {
        this.GUI = false;
        this.TOP_LEFT = new Position(0, 0);
        this.BOTTOM_RIGHT = new Position(Config.WIDTH - 1, Config.HEIGHT - 1);
    }

    // --------------------------------- Robot Management ---------------------------------

    /**
     * Sets the current robot by name.
     * @param name The name of the robot to set as current
     */
    public void setCurrentRobotByName(String name) {
        for (Robot r : robots) {
            if (r.getName().equals(name)) {
                currentRobot = r;
                return;
            }
        }
    }

    /**
     * Sets the current robot directly.
     * @param robot The robot to set as current
     */
    public void setCurrentRobot(Robot robot) {
        this.currentRobot = robot;
    }

    /**
     * Adds a robot to the world and assigns it a random free position.
     * @param robot The robot to add
     */
    public void addRobot(Robot robot) {
        robot.setPosition(findRandomOpenPosition());
        robot.setWorld(this);
        robots.add(robot);
        currentRobot = robot;
    }

    /**
     * Deletes all robots that have a DEAD status.
     */
    public void deleteDeadBots() {
        robots.removeIf(r -> r.getStatus() == OperationalStatus.DEAD);
        if (GUI && gui != null) gui.update();
    }

    // --------------------------------- Movement & Validation ---------------------------------

    /**
     * Checks if a new position is allowed for the current robot.
     * Considers other robots and obstacles (except bottomless pits).
     *
     * @param newPosition The new position to check
     * @return true if movement is allowed, false otherwise
     */
    public boolean isNewPositionAllowed(Position newPosition) {
        if (newPosition == null) return false;

        // Check for collision with other robots
        for (Robot r : robots) {
            if (r == null) continue;

            // Skip the current robot safely
            if (r.equals(currentRobot)) continue;

            Position rPos = r.getPosition();
            if (rPos != null && rPos.equals(newPosition)) {
                return false; // Obstructed by another robot
            }
        }

        // Check obstacles (excluding bottomless pits)
        for (Obstacle o : obstacleList) {
            if (o == null) continue;

            if ((newPosition.isIn(o.getTopLeft(), o.getBottomRight())
                    || o.blocksPath(currentRobot.getPosition(), newPosition))
                    && o.getType() != ObstacleType.BOTTOMLESS_PIT) {
                return false; // Obstructed by obstacle
            }
        }

        return true; // free to move
    }


    /**
     * Checks if a new position is allowed for launching based on the current robot's positions and obstacles.
     * @param newPosition The new position to check.
     * @return true if the new position is allowed, false otherwise.
     */
    public boolean isLaunchAllowed(Position newPosition) {
        for (Robot robot : robots) {
            if (robot.getName().equals(currentRobot.getName())) continue;
            if (robot.getPosition().equals(newPosition)) return false;
        }
        for (Obstacle obstacle : obstacleList) {
            if (newPosition.isIn(obstacle.getTopLeft(), obstacle.getBottomRight())) return false;
        }
        return true;
    }

    /**
     * Checks if the movement to a position is obstructed by a mountain.
     * @param newPos Target position
     * @return true if obstructed, false otherwise
     */
    public boolean isMovementObstructed(Position newPos) {
        for (Obstacle o : obstacleList) {
            if (o.getType() == ObstacleType.MOUNTAIN && newPos.isIn(o.getTopLeft(), o.getBottomRight()))
                return true;
        }
        return false;
    }

    /**
     * Updates the current robot's position based on its direction and steps.
     * Handles collisions, bottomless pits, and out-of-bounds movements.
     * @param nrSteps Number of steps to move
     * @return UpdateResponse indicating the outcome
     */
    public UpdateResponse updatePosition(int nrSteps) {
        if (currentRobot == null) return UpdateResponse.FAILURE_OBSTRUCTED;

        Position oldPos = currentRobot.getPosition();
        Position pos = oldPos.newPos(currentRobot.getCurrentDirection(), nrSteps);

        // Check if move is within bounds and allowed
        if (pos.isIn(TOP_LEFT, BOTTOM_RIGHT)) {
            if (isNewPositionAllowed(pos)) {
                currentRobot.setPosition(pos);

                if (GUI && gui != null) gui.update();

                // Check bottomless pits
                for (Obstacle o : getObstacles()) {
                    if (o.getType() == ObstacleType.BOTTOMLESS_PIT
                            && (o.blocksPosition(pos) || o.blocksPath(oldPos, pos))) {
                        currentRobot.setStatus(OperationalStatus.DEAD);
                        return UpdateResponse.DIED_FELL_IN_PIT;
                    }
                }
                return UpdateResponse.SUCCESS;
            } else {
                if (GUI && gui != null) gui.update();
                return UpdateResponse.FAILURE_OBSTRUCTED; // Correctly blocked
            }
        } else {
            currentRobot.setStatus(OperationalStatus.DEAD);
            if (GUI && gui != null) gui.update();
            return UpdateResponse.FAILURE_OUT_OF_BOUNDS;
        }
    }

    // --------------------------------- Helper Methods ---------------------------------

    /**
     * Finds a random free position not occupied by obstacles or other robots.
     * @return Position object
     */
    private Position findRandomOpenPosition() {
        Random rand = new Random();
        Position pos;
        int attempts = 0;
        do {
            if (++attempts > 100) throw new IllegalStateException("No open positions available.");
            int x = rand.nextInt(Config.WIDTH);
            int y = rand.nextInt(Config.HEIGHT);
            pos = new Position(x, y);
        } while (!isNewPositionAllowed(pos));
        return pos;
    }

    // --------------------------------- Getters ---------------------------------

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Robot getCurrentRobot() { return currentRobot; }

    /**
     * Returns the list of robots.
     * Alias for getRobots to fix `getBots()` errors in tests.
     * @return List of robots
     */
    public List<Robot> getBots() { return robots; }

    public List<Robot> getRobots() { return robots; }

    public List<Obstacle> getObstacles() { return obstacleList; }

    public Position getTOP_LEFT() { return TOP_LEFT; }

    public Position getBOTTOM_RIGHT() { return BOTTOM_RIGHT; }

    public void setRobots(List<Robot> robots) {
        this.robots = robots;
    }

    public List<Obstacle> getObstacleList() {
        return obstacleList;
    }

    public void setObstacleList(List<Obstacle> obstacleList) {
        this.obstacleList = obstacleList;
    }

    public Maze getMaze() {
        return maze;
    }

    public void setMaze(Maze maze) {
        this.maze = maze;
    }

    public WorldGUI getGui() {
        return gui;
    }

    public void setGui(WorldGUI gui) {
        this.gui = gui;
    }

    public boolean isGUI() {
        return GUI;
    }
}
