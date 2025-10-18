package za.co.wethinkcode.robots.domain.world;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import jakarta.persistence.*;
import za.co.wethinkcode.robots.domain.model.*;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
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
    @OneToMany(mappedBy = "world", cascade = CascadeType.ALL, fetch=FetchType.LAZY, orphanRemoval = true)
    private List<Robot> robots = new ArrayList<>();

    /** List of obstacles in the world */
    @OneToMany(mappedBy = "world", cascade = CascadeType.ALL, fetch=FetchType.LAZY, orphanRemoval = true)
    private List<Obstacle> obstacleList = new ArrayList<>();

    /** The maze that generates obstacles */
    @Transient
    private Maze maze;

    /** The robot currently active in the world */
    @Transient
    private Robot currentRobot;

    /** Top-left boundary of the world */
    @Transient
    private Position TOP_LEFT;

    /** Bottom-right boundary of the world */
    @Transient
    private Position BOTTOM_RIGHT;

    /** Optional GUI for the world */
    @Transient
    private WorldGUI gui;

    /** Whether to enable GUI */
    @Transient
    private boolean GUI;

    /**
     * Constructor to create a world.
     * @param GUI Whether the GUI should be enabled
     */
    public World(boolean GUI) {
        if (Config.WIDTH <= 0) Config.WIDTH = 200;
        if (Config.HEIGHT <= 0) Config.HEIGHT = 200;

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

    public void setCurrentRobotByName(String name) {
        Robot found = getRobotByName(name);
        if (found != null) {
            currentRobot = found;
        } else {
            currentRobot = null; // prevents old stale reference
        }
    }


    /**
     * Finds and returns a robot by its name.
     * @param name The name of the robot.
     * @return The matching robot, or null if not found.
     */
    public Robot getRobotByName(String name) {
        if (name == null) return null;
        for (Robot robot : robots) {
            if (robot != null && name.equals(robot.getName())) {
                return robot;
            }
        }
        return null;
    }


    public void setCurrentRobot(Robot robot) {
        this.currentRobot = robot;
    }

    /**
     * Adds a robot to the world.
     *
     * If the robot already has an assigned position (e.g. tests or callers set it explicitly),
     * we **do not** override it. Otherwise a random open position will be chosen.
     *
     * The robot's world reference is set, and the newly added robot becomes the currentRobot.
     *
     * @param robot the robot to add
     */
    public void addRobot(Robot robot) {
        // Only assign a random open position if the robot doesn't already have one.
        if (robot.getPosition() == null) {
            robot.setPosition(findRandomOpenPosition());
        }
        robot.setWorld(this);
        robots.add(robot);
        // Make the newly added robot the current robot for subsequent commands
        currentRobot = robot;
    }

    /**
     * Remove robots whose status is DEAD and update GUI if enabled.
     * Defensive: ignore null entries.
     */
    public void deleteDeadBots() {
        robots.removeIf(r -> r == null || r.getStatus() == OperationalStatus.DEAD);
        if (GUI && gui != null) gui.update();
    }

    // --------------------------------- Movement & Validation ---------------------------------

    /**
     * Determines if a candidate position is allowed for movement (i.e. not occupied or blocked).
     *
     * Defensive: handles null robots and obstacles and avoids dereferencing a null currentRobot.
     *
     * @param newPosition the position to validate
     * @return true if allowed, false otherwise
     */
    public boolean isNewPositionAllowed(Position newPosition) {
        if (newPosition == null) return false;

        // Check collisions with other robots (ignore the currentRobot itself)
        for (Robot r : robots) {
            if (r == null) continue;
            if (r.equals(currentRobot)) continue; // skip the robot that is moving
            Position rPos = r.getPosition();
            if (rPos != null && rPos.equals(newPosition)) {
                return false;
            }
        }

        // If currentRobot is null, we cannot compute blocksPath reliably; only check direct occupancy.
        if (currentRobot == null) {
            for (Obstacle o : obstacleList) {
                if (o == null) continue;
                if (newPosition.isIn(o.getTopLeft(), o.getBottomRight())
                        && o.getType() != ObstacleType.BOTTOMLESS_PIT) {
                    return false;
                }
            }
            return true;
        }

        // Check obstacles: either the target is inside an obstacle, or the path from current -> target is blocked.
        for (Obstacle o : obstacleList) {
            if (o == null) continue;
            boolean inside = newPosition.isIn(o.getTopLeft(), o.getBottomRight());
            boolean pathBlocked = o.blocksPath(currentRobot.getPosition(), newPosition);
            if ((inside || pathBlocked) && o.getType() != ObstacleType.BOTTOMLESS_PIT) {
                return false;
            }
        }

        return true;
    }

    /**
     * Determines whether launching a robot at the given position is allowed.
     *
     * This checks that no other robot occupies the position and that the position does not sit
     * inside any non-bottomless-pit obstacle.
     *
     * @param newPosition the position where a robot would be launched
     * @return true when launching is allowed, false when obstructed
     */
    public boolean isLaunchAllowed(Position newPosition) {
        if (newPosition == null) return false;

        // Check if any existing robot already occupies the requested launch position.
        for (Robot robot : robots) {
            if (robot == null) continue;
            Position rp = robot.getPosition();
            if (rp != null && rp.equals(newPosition)) {
                return false;
            }
        }

        // Check obstacles (cannot launch into an obstacle)
        for (Obstacle obstacle : obstacleList) {
            if (obstacle == null) continue;
            if (newPosition.isIn(obstacle.getTopLeft(), obstacle.getBottomRight())) {
                return false;
            }
        }

        return true;
    }

    public JsonArray getObjectsInDirection(Robot robot) {
        JsonArray objects = new JsonArray();
        if (robot == null) return objects;

        Position pos = robot.getPosition();
        Direction dir = robot.getCurrentDirection();

        // Look distance — use Config or a fixed value
        int lookDistance = 10;

        for (int step = 1; step <= lookDistance; step++) {
            int x = pos.getX();
            int y = pos.getY();

            switch (dir) {
                case NORTH -> y += step;
                case SOUTH -> y -= step;
                case EAST  -> x += step;
                case WEST  -> x -= step;
            }

            // Out-of-bounds check
            if (x < 0 || y < 0 || x >= Config.WIDTH || y >= Config.HEIGHT) break;

            Position checkPos = new Position(x, y);

            // Check obstacles first
            for (Obstacle obs : obstacleList) {
                if (obs == null) continue;
                if (checkPos.isIn(obs.getTopLeft(), obs.getBottomRight())) {
                    JsonObject obj = new JsonObject();
                    obj.addProperty("type", obs.getType().name().toLowerCase());
                    obj.addProperty("distance", step);
                    objects.add(obj);
                    break; // Only report the first object in this step
                }
            }

            // Check other robots (ignore self)
            for (Robot r : robots) {
                if (r == null || r.equals(robot)) continue;
                if (r.getPosition().equals(checkPos)) {
                    JsonObject obj = new JsonObject();
                    obj.addProperty("type", "robot");
                    obj.addProperty("distance", step);
                    objects.add(obj);
                    break; // Only report the first object in this step
                }
            }
        }

        return objects;
    }

    public boolean isMovementObstructed(Position newPos) {
        for (Obstacle o : obstacleList) {
            if (o.getType() == ObstacleType.MOUNTAIN && newPos.isIn(o.getTopLeft(), o.getBottomRight()))
                return true;
        }
        return false;
    }

    public UpdateResponse updatePosition(int nrSteps) {
        if (currentRobot == null) return UpdateResponse.FAILURE_OBSTRUCTED;

        Position oldPos = currentRobot.getPosition();
        Position pos = oldPos.newPos(currentRobot.getCurrentDirection(), nrSteps);

        if (pos.isIn(TOP_LEFT, BOTTOM_RIGHT)) {
            if (isNewPositionAllowed(pos)) {
                currentRobot.setPosition(pos);
                if (GUI && gui != null) gui.update();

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
                return UpdateResponse.FAILURE_OBSTRUCTED;
            }
        } else {
            currentRobot.setStatus(OperationalStatus.DEAD);
            if (GUI && gui != null) gui.update();
            return UpdateResponse.FAILURE_OUT_OF_BOUNDS;
        }
    }

    // --------------------------------- Helper Methods ---------------------------------

    public Position findRandomOpenPosition() {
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

    // --------------------------------- Getters & Setters ---------------------------------

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Robot getCurrentRobot() { return currentRobot; }

    public List<Robot> getBots() { return robots; }
    public List<Robot> getRobots() { return robots; }

    public List<Obstacle> getObstacles() { return obstacleList; }

    public Position getTOP_LEFT() { return TOP_LEFT; }
    public Position getBOTTOM_RIGHT() { return BOTTOM_RIGHT; }

    public void setRobots(List<Robot> robots) { this.robots = robots; }

    public List<Obstacle> getObstacleList() { return obstacleList; }
    public void setObstacleList(List<Obstacle> obstacleList) { this.obstacleList = obstacleList; }

    public Maze getMaze() { return maze; }
    public void setMaze(Maze maze) { this.maze = maze; }

    public WorldGUI getGui() { return gui; }
    public void setGui(WorldGUI gui) { this.gui = gui; }

    public boolean isGUI() { return GUI; }
}
