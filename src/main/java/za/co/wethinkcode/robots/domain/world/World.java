package za.co.wethinkcode.robots.domain.world;

import jakarta.persistence.*;
import org.json.JSONArray;
import org.json.JSONObject;
import za.co.wethinkcode.robots.domain.model.OperationalStatus;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.domain.model.UpdateResponse;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.domain.maze.Maze;
import za.co.wethinkcode.robots.domain.robot.Robot;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.logging.Logger;

import static za.co.wethinkcode.robots.domain.model.UpdateResponse.*;
import static za.co.wethinkcode.robots.infrastructure.config.Config.*;

/**
 * Represents the game world containing robots and obstacles.
 * Manages world boundaries, robot movements, and game state.
 * Persisted in the database as part of the game configuration.
 */
@Entity
@Table(name = "worlds")
public class World {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "worldheight")
    public int worldheight;

    @Column(name = "worldwidth")
    public int worldwidth;

    @Column(name = "worldname")
    public int worldname;

    @OneToMany(mappedBy = "world", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<za.co.wethinkcode.robots.domain.robot.Robot> robots = new ArrayList<>();

    @OneToMany(mappedBy = "world", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<za.co.wethinkcode.robots.domain.obstacle.Obstacle> obstacleList = new ArrayList<>();

    @Transient
    private final Position TOP_LEFT;
    @Transient
    private final Position BOTTOM_RIGHT;
    @Transient
    private final Maze maze;
    @Transient
    private Robot currentRobot;
    @Transient
    private WorldGUI gui;
    @Transient
    private final boolean GUI;
    @Transient
    private int MAX_ROBOTS;
    @Transient
    private static final Logger LOGGER = Logger.getLogger(World.class.getName());

    /**
     * Default constructor required by JPA.
     */
    public World() {
        this.GUI = false;
        this.maze = null;
        this.TOP_LEFT = null;
        this.BOTTOM_RIGHT = null;
    }

    /**
     * Creates a world with GUI setting and maze configuration.
     * @param GUI Whether GUI is enabled
     * @param mazeConfig The maze configuration string
     */
    public World(boolean GUI, String mazeConfig) {
        this.GUI = GUI;
        this.maze = new Maze(mazeConfig);
        this.obstacleList = maze.getObstacles();
        this.TOP_LEFT = new Position(1, 1);
        this.BOTTOM_RIGHT = new Position(maze.getWidth(), maze.getHeight());
    }

    /**
     * Creates a world with specific dimensions and maze.
     * @param GUI Whether GUI is enabled
     * @param width World width
     * @param height World height
     * @param maze The maze instance
     */
    public World(boolean GUI, int width, int height, Maze maze) {
        this.GUI = GUI;
        this.worldwidth = width;
        this.worldheight = height;
        this.maze = maze;
        this.obstacleList = maze.getObstacles();
        this.TOP_LEFT = new Position(1, 1);
        this.BOTTOM_RIGHT = new Position(width, height);
    }

    /**
     * Creates a basic world with default dimensions.
     * @param GUI Whether GUI is enabled
     */
    public World(boolean GUI) {
        this.GUI = GUI;
        this.worldwidth = 100;
        this.worldheight = 100;
        this.maze = null;
        this.obstacleList = new ArrayList<>();
        this.TOP_LEFT = new Position(1, 1);
        this.BOTTOM_RIGHT = new Position(worldwidth, worldheight);
    }

    /**
     * Gets the database ID.
     * @return The world ID
     */
    public Integer getId() { return id; }

    /**
     * Sets the database ID.
     * @param id The ID to set
     */
    public void setId(Integer id) { this.id = id; }

    /**
     * Gets the world height.
     * @return The height
     */
    public int getWorldheight() { return worldheight; }

    /**
     * Sets the world height.
     * @param worldheight The height to set
     */
    public void setWorldheight(int worldheight) { this.worldheight = worldheight; }

    /**
     * Gets the world width.
     * @return The width
     */
    public int getWorldwidth() { return worldwidth; }

    /**
     * Sets the world width.
     * @param worldwidth The width to set
     */
    public void setWorldwidth(int worldwidth) { this.worldwidth = worldwidth; }

    /**
     * Gets all robots in the world.
     * @return List of robots
     */
    public List<Robot> getRobots() { return robots; }

    /**
     * Sets the robots in the world.
     * @param robots The robots to set
     */
    public void setRobots(List<Robot> robots) { this.robots = robots; }

    /**
     * Gets all obstacles in the world.
     * @return List of obstacles
     */
    public List<Obstacle> getObstacles() { return obstacleList; }

    /**
     * Sets the obstacles in the world.
     * @param obstacles The obstacles to set
     */
    public void setObstacles(List<Obstacle> obstacles) { this.obstacleList = obstacles; }

    /**
     * Gets the currently active robot.
     * @return The current robot
     */
    public Robot getCurrentRobot() { return currentRobot; }

    /**
     * Sets the currently active robot.
     * @param currentRobot The robot to set as current
     */
    public void setCurrentRobot(Robot currentRobot) { this.currentRobot = currentRobot; }

    /**
     * Gets the world GUI instance.
     * @return The GUI instance
     */
    public WorldGUI getGui() { return gui; }

    /**
     * Sets the world GUI instance.
     * @param gui The GUI to set
     */
    public void setGui(WorldGUI gui) { this.gui = gui; }

    /**
     * Checks if GUI is enabled.
     * @return True if GUI is enabled
     */
    public boolean isGUI() { return GUI; }

    /**
     * Gets the maximum number of robots allowed.
     * @return The max robots count
     */
    public int getMAX_ROBOTS() { return MAX_ROBOTS; }

    /**
     * Sets the maximum number of robots allowed.
     * @param MAX_ROBOTS The max robots count to set
     */
    public void setMAX_ROBOTS(int MAX_ROBOTS) { this.MAX_ROBOTS = MAX_ROBOTS; }

    /**
     * Gets the top-left boundary position.
     * @return The top-left position
     */
    public Position getTOP_LEFT() { return TOP_LEFT; }

    /**
     * Gets the bottom-right boundary position.
     * @return The bottom-right position
     */
    public Position getBOTTOM_RIGHT() { return BOTTOM_RIGHT; }

    /**
     * Gets the world maze.
     * @return The maze instance
     */
    public Maze getMaze() { return maze; }

    /**
     * Gets the world name.
     * @return The world name
     */
    public int getWorldname() {return worldname;}

    /**
     * Gets all robots in the world (alias for getRobots).
     * @return List of robots
     */
    public List<Robot> getBots() {
        return robots;
    }

    /**
     * Sets the current robot by name.
     * @param name The name of the robot to set as current
     */
    public void setCurrentRobotByName(String name) {
        for (Robot robot : robots) {
            if (robot.getName().equals(name)) {
                this.currentRobot = robot;
                break;
            }
        }
    }

    /**
     * Removes all dead robots from the world.
     */
    public void deleteDeadBots() {
        robots.removeIf(robot -> robot.getStatus() == OperationalStatus.DEAD);
    }

    /**
     * Checks if a position is valid for robot launch.
     * @param pos The position to check
     * @return True if position is within bounds and not obstructed
     */
    public boolean isLaunchAllowed(Position pos) {
        return pos.getX() > 0 && pos.getX() <= worldwidth && pos.getY() > 0 && pos.getY() <= worldheight && !isMovementObstructed(pos);
    }

    /**
     * Updates the current robot's position.
     * @param steps Number of steps to move
     * @return UpdateResponse indicating success or failure
     */
    public UpdateResponse updatePosition(int steps) {
        if (currentRobot == null) return UpdateResponse.FAILURE_OBSTRUCTED;
        int newX = currentRobot.getPosition().getX();
        int newY = currentRobot.getPosition().getY();
        switch (currentRobot.getCurrentDirection()) {
            case NORTH -> newY -= steps;
            case SOUTH -> newY += steps;
            case EAST -> newX += steps;
            case WEST -> newX -= steps;
        }
        Position newPosition = new Position(newX, newY);
        for (Obstacle obstacle : getObstacles()) {
            if (obstacle.getType() == ObstacleType.BOTTOMLESS_PIT && obstacle.blocksPosition(newPosition)) {
                currentRobot.setStatus(OperationalStatus.DEAD);
                return UpdateResponse.FAILURE_OBSTRUCTED;
            }
        }
        if (isLaunchAllowed(newPosition)) {
            currentRobot.setPosition(newPosition);
            return UpdateResponse.SUCCESS;
        } else {
            return UpdateResponse.FAILURE_OBSTRUCTED;
        }
    }

    /**
     * Checks if a position is obstructed by obstacles.
     * @param pos The position to check
     * @return True if position is obstructed
     */
    public boolean isMovementObstructed(Position pos) {
        for (Obstacle obstacle : getObstacles()) {
            if (obstacle.getType() == ObstacleType.MOUNTAIN && obstacle.blocksPosition(pos)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Handles a robot command.
     * @param command The command to execute
     */
    public void handleCommand(String command) {
        if (currentRobot == null) return;
        switch (command) {
            case "MOVE_FORWARD" -> updatePosition(1);
            case "MOVE_BACKWARD" -> updatePosition(-1);
            case "TURN_LEFT" -> currentRobot.setCurrentDirection(currentRobot.getCurrentDirection().turnLeft());
            case "TURN_RIGHT" -> currentRobot.setCurrentDirection(currentRobot.getCurrentDirection().turnRight());
            case "FIRE" -> fireProjectile();
        }
    }

    /**
     * Fires a projectile from the current robot's position.
     */
    public void fireProjectile() {
        if (currentRobot == null) return;
        Position robotPos = currentRobot.getPosition();
        switch (currentRobot.getCurrentDirection()) {
            case NORTH -> fireAtPosition(new Position(robotPos.getX(), robotPos.getY() - 1));
            case SOUTH -> fireAtPosition(new Position(robotPos.getX(), robotPos.getY() + 1));
            case EAST -> fireAtPosition(new Position(robotPos.getX() + 1, robotPos.getY()));
            case WEST -> fireAtPosition(new Position(robotPos.getX() - 1, robotPos.getY()));
        }
    }

    /**
     * Fires at a specific position.
     * @param pos The position to fire at
     */
    public void fireAtPosition(Position pos) {
        for (Obstacle obstacle : obstacleList) {
            if (obstacle.getPosition().equals(pos)) {
                return;
            }
        }
    }

    /**
     * Handles a command and returns a response.
     * @param commandJson The command in JSON format
     * @return Response as JSON string
     */
    public String handleCommandAndGetResponse(String commandJson) {
        com.google.gson.JsonObject request = com.google.gson.JsonParser.parseString(commandJson).getAsJsonObject();
        String robotName = request.get("robot").getAsString();
        String commandName = request.get("command").getAsString();
        com.google.gson.JsonArray args = request.get("arguments").getAsJsonArray();
        setCurrentRobotByName(robotName);
        za.co.wethinkcode.robots.application.Commands.Command command;
        com.google.gson.JsonObject response = new com.google.gson.JsonObject();
        com.google.gson.JsonObject data = new com.google.gson.JsonObject();
        try {
            switch (commandName) {
                case "launch" -> command = za.co.wethinkcode.robots.application.Commands.robot.LaunchCommand.getInstance(robotName, args);
                case "forward" -> command = za.co.wethinkcode.robots.application.Commands.robot.MoveCommand.getInstance("forward", String.valueOf(args.get(0).getAsInt()));
                case "back" -> command = za.co.wethinkcode.robots.application.Commands.robot.MoveCommand.getInstance("back", String.valueOf(args.get(0).getAsInt()));
                case "turn" -> command = za.co.wethinkcode.robots.application.Commands.robot.TurnCommand.getInstance(String.valueOf(args.get(0)));
                case "state" -> command = za.co.wethinkcode.robots.application.Commands.robot.StateCommand.getInstance();
                case "look" -> command = za.co.wethinkcode.robots.application.Commands.robot.look.LookCommand.getInstance();
                case "help" -> command = za.co.wethinkcode.robots.application.Commands.server.HelpCommand.getInstance();
                case "fire" -> command = za.co.wethinkcode.robots.application.Commands.robot.FireCommand.getInstance();
                case "reload" -> command = za.co.wethinkcode.robots.application.Commands.robot.ReloadCommand.getInstance();
                case "repair" -> command = za.co.wethinkcode.robots.application.Commands.robot.RepairCommand.getInstance();
                case "orientation" -> {
                    response.addProperty("result", "OK");
                    data.addProperty("message", "Done");
                    data.addProperty("orientation", getCurrentRobot().getCurrentDirection().toString());
                    response.add("data", data);
                    return response.toString();
                }
                default -> throw new IllegalArgumentException("Unsupported command");
            }
        } catch (Exception e) {
            response.addProperty("result", "ERROR");
            data.addProperty("message", "Invalid command arguments");
            response.add("data", data);
            return response.toString();
        }
        response = command.execute(this);
        Robot currentRobot = getCurrentRobot();
        if (response.has("result") && "OK".equals(response.get("result").getAsString())) {
            response.add("state", com.google.gson.JsonParser.parseString(currentRobot.state()).getAsJsonObject());
            if (currentRobot.getStatus() != OperationalStatus.DEAD) {
                currentRobot.setStatus(OperationalStatus.NORMAL);
            }
        }
        if (!commandName.equals("reload") && !commandName.equals("repair")) {
            if (currentRobot != null && currentRobot.getStatus() != OperationalStatus.DEAD) {
                currentRobot.setStatus(OperationalStatus.NORMAL);
            }
        }
        return response.toString();
    }

    /**
     * Adds a robot to the world.
     * @param robot The robot to add
     */
    public void addRobot(Robot robot) {
        if (robots == null) {
            robots = new ArrayList<>();
        }
        robots.add(robot);
        robot.setWorld(this);
    }

    /**
     * Sets the world name.
     * @param name The name to set
     */
    public void setName(String name) {
        // Optionally store a name for the world if needed
    }

    /**
     * Checks if a new position is allowed (alias for isLaunchAllowed).
     * @param pos The position to check
     * @return True if position is valid
     */
    public boolean isNewPositionAllowed(Position pos) {
        return isLaunchAllowed(pos);
    }
}