package za.co.wethinkcode.robots.domain.world;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import jakarta.persistence.*;
import za.co.wethinkcode.robots.domain.maze.Maze;
import za.co.wethinkcode.robots.domain.model.Direction;
import za.co.wethinkcode.robots.domain.model.OperationalStatus;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.domain.model.UpdateResponse;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.infrastructure.config.Config;
import za.co.wethinkcode.robots.presentation.server.Server;
import za.co.wethinkcode.robots.presentation.server.console.MultiServers;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Entity
@Table(name = "worlds")
public class World {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "name", nullable = true)
    private String name;

    @OneToMany(mappedBy = "world", cascade = CascadeType.ALL, orphanRemoval = true) // Changed from "associatedWorld" to "world"
    private List<Robot> robots = new ArrayList<>();

    @OneToMany(mappedBy = "world", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Obstacle> obstacles = new ArrayList<>();

    @Transient
    private Maze maze;

    @Transient
    private Robot currentRobot;

    @Transient
    private Position TOP_LEFT;

    @Transient
    private Position BOTTOM_RIGHT;

    @Transient
    private Position CENTER = new Position(0, 0);

    /**
     * Constructs a new World instance with the specified maze configuration.
     *
     * @param mazeConfig The configuration string for the maze (e.g., obstacle mode)
     */
    public World(String mazeConfig) {
        this.maze = new Maze(mazeConfig); // Initialize maze with the provided config
        this.obstacles.addAll(maze.getObstacleList()); // Copy obstacles from maze
        // Set world boundaries based on Config
        this.TOP_LEFT = new Position(-Config.WIDTH / 2, -Config.HEIGHT / 2);
        this.BOTTOM_RIGHT = new Position(Config.WIDTH / 2, Config.HEIGHT / 2);
    }

    /**
     * Default constructor for JPA.
     */
    public World() {
        // Default constructor required for JPA
    }

    /**
     * Updates the position of the current robot based on the number of steps.
     *
     * @param nrSteps The number of steps to move
     * @return UpdateResponse indicating success or failure
     */
    public UpdateResponse updatePosition(int nrSteps) {
        Position newPos = currentRobot.getPosition().newPos(currentRobot.getCurrentDirection(), nrSteps);
        if (!newPos.isIn(TOP_LEFT, BOTTOM_RIGHT)) {
            return UpdateResponse.FAILURE_OUT_OF_BOUNDS;
        }
        for (Obstacle o : obstacles) {
            if (o.blocksPath(currentRobot.getPosition(), newPos)) {
                return UpdateResponse.FAILURE_OBSTRUCTED;
            }
        }
        for (Robot r : robots) {
            if (r != currentRobot && r.getPosition().equals(newPos)) {
                return UpdateResponse.FAILURE_OBSTRUCTED;
            }
        }
        currentRobot.setPosition(newPos);
        return UpdateResponse.SUCCESS;
    }

    /**
     * Updates the direction of the current robot.
     *
     * @param turnRight Whether to turn right (true) or left (false)
     */
    public void updateDirection(boolean turnRight) {
        Direction newDir = turnRight ? currentRobot.getCurrentDirection().turnRight() : currentRobot.getCurrentDirection().turnLeft();
        currentRobot.setCurrentDirection(newDir);
    }

    /**
     * Gets the current state of the current robot in JSON format.
     *
     * @return A string representing the JSON state of the current robot
     */
    public String getCurrentRobotState() {
        JsonObject state = new JsonObject();
        state.add("position", JsonParser.parseString("[" + currentRobot.getPosition().getX() + "," + currentRobot.getPosition().getY() + "]"));
        state.addProperty("direction", currentRobot.getCurrentDirection().toString());
        state.addProperty("shields", currentRobot.getShield());
        state.addProperty("shots", currentRobot.getShots());
        state.addProperty("status", currentRobot.getStatus().toString());
        return state.toString();
    }

    /**
     * Gets the list of all robots in the world.
     *
     * @return The list of robots
     */
    public List<Robot> getRobots() {
        return robots;
    }

    /**
     * Gets a copy of the list of all robots in the world.
     *
     * @return A new list containing all robots
     */
    public List<Robot> getBots() {
        return new ArrayList<>(robots);
    }

    /**
     * Gets the current robot.
     *
     * @return The current robot
     */
    public Robot getCurrentRobot() {
        return currentRobot;
    }

    /**
     * Sets the current robot by its name.
     *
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
     * Gets the list of all obstacles in the world.
     *
     * @return The list of obstacles
     */
    public List<Obstacle> getObstacles() {
        return obstacles;
    }

    /**
     * Adds a robot to the world.
     *
     * @param robot The robot to add
     */
    public void addRobot(Robot robot) {
        robot.setPosition(findRandomOpenPosition());
        robot.setWorld(this); // Use setWorld to maintain existing method name
        robots.add(robot);
        currentRobot = robot; // Set as current robot for immediate use
    }

    /**
     * Finds a random open position in the world that is not blocked by obstacles or other robots.
     *
     * @return A random open position
     */
    private Position findRandomOpenPosition() {
        Random rand = new Random();
        Position pos;
        do {
            int x = rand.nextInt(Config.WIDTH) - Config.WIDTH / 2;
            int y = rand.nextInt(Config.HEIGHT) - Config.HEIGHT / 2;
            pos = new Position(x, y);
        } while (!isPositionOpen(pos));
        return pos;
    }

    /**
     * Checks if a position is open (not blocked by obstacles or robots).
     *
     * @param pos The position to check
     * @return true if the position is open, false otherwise
     */
    private boolean isPositionOpen(Position pos) {
        for (Obstacle o : obstacles) {
            if (o.blocksPosition(pos)) return false;
        }
        for (Robot r : robots) {
            if (r.getPosition().equals(pos)) return false;
        }
        return true;
    }

    /**
     * Removes all robots with DEAD status from the world.
     */
    public void deleteDeadBots() {
        robots.removeIf(r -> r.getStatus() == OperationalStatus.DEAD);
    }

    /**
     * Gets the bottom-right corner of the world.
     *
     * @return The bottom-right position
     */
    public Position getBOTTOM_RIGHT() {
        return BOTTOM_RIGHT;
    }

    /**
     * Gets the width of the world.
     *
     * @return The width of the world
     */
    public int getWorldwidth() {
        return Config.WIDTH;
    }

    /**
     * Gets the height of the world.
     *
     * @return The height of the world
     */
    public int getWorldheight() {
        return Config.HEIGHT;
    }

    /**
     * Handles a command and returns a JSON response.
     * <p>
     * Note: This method is a placeholder and should be implemented to parse and execute commands.
     *
     * @param requestBody The JSON string containing the command
     * @return A JsonObject containing the response
     */
    public JsonObject handleCommandAndGetResponse(String requestBody) {
        // Implement command handling logic here, similar to Server.handleCommand
        // For simplicity, assume it's processed and return a sample response
        // In real code, parse requestBody and execute
        JsonObject response = new JsonObject();
        response.addProperty("result", "OK");
        return response;
    }

    /**
     * Sets the name of the world.
     *
     * @param name The name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the name of the world.
     *
     * @return The world name
     */
    public String getName() {
        return name;
    }

    /**
     * Moves the current robot forward by the specified number of steps.
     *
     * @param steps The number of steps to move forward
     * @return true if the move was successful, false if obstructed or out of bounds
     */
    public boolean moveRobotForward(int steps) {
        return updatePosition(steps) == UpdateResponse.SUCCESS;
    }

    /**
     * Moves the current robot backward by the specified number of steps.
     *
     * @param steps The number of steps to move backward
     * @return true if the move was successful, false if obstructed or out of bounds
     */
    public boolean moveRobotBack(int steps) {
        return updatePosition(-steps) == UpdateResponse.SUCCESS;
    }

    /**
     * Turns the current robot to the left.
     *
     * @return true if the turn was successful
     */
    public boolean turnRobotLeft() {
        updateDirection(false);
        return true;
    }

    /**
     * Turns the current robot to the right.
     *
     * @return true if the turn was successful
     */
    public boolean turnRobotRight() {
        updateDirection(true);
        return true;
    }

    /**
     * Repairs the current robot by restoring its shields.
     *
     * @return true if the repair was successful, false if no robot is active
     */
    public boolean repairRobot() {
        if (currentRobot == null) {
            return false;
        }
        currentRobot.setShield(currentRobot.getMaxShield());
        currentRobot.setStatus(OperationalStatus.NORMAL);
        return true;
    }

    /**
     * Reloads the current robot's ammunition.
     *
     * @return true if the reload was successful, false if no robot is active
     */
    public boolean reloadRobot() {
        if (currentRobot == null) {
            return false;
        }
        currentRobot.setShots(currentRobot.getMaxShots());
        currentRobot.setStatus(OperationalStatus.NORMAL);
        return true;
    }

    /**
     * Checks if a position is obstructed by an obstacle or another robot.
     * <p>
     * Used by FireCommand to determine if a shot is blocked.
     *
     * @param position The position to check
     * @return true if the position is obstructed, false otherwise
     */
    public boolean isMovementObstructed(Position position) {
        if (!position.isIn(TOP_LEFT, BOTTOM_RIGHT)) {
            return true;
        }
        for (Obstacle o : obstacles) {
            if (o.blocksPosition(position)) {
                return true;
            }
        }
        for (Robot r : robots) {
            if (r != currentRobot && r.getPosition().equals(position)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Gets the database ID.
     *
     * @return The ID
     */
    public Integer getId() {
        return id;
    }

    /**
     * Sets the database ID.
     *
     * @param id The ID to set
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * Gets the current world instance from the active server.
     *
     * @return The current world instance
     */
    public World getWorld() {
        Server server = MultiServers.getServer();
        return server != null ? server.getWorld() : this;
    }
}