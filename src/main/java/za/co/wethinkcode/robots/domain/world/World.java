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
 * The World class represents the game world where robots and obstacles exist.
 * It contains methods to manage robots, check positions, and update their states.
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

    public World() {
        this.GUI = false;
        this.maze = null;
        this.TOP_LEFT = null;
        this.BOTTOM_RIGHT = null;
    }

    public World(boolean GUI, String mazeConfig) {
        this.GUI = GUI;
        this.maze = new Maze(mazeConfig);
        this.obstacleList = maze.getObstacles();
        this.TOP_LEFT = new Position(1, 1);
        this.BOTTOM_RIGHT = new Position(maze.getWidth(), maze.getHeight());
    }

    // Additional constructor as required by MultiServers.java
    public World(boolean GUI, int width, int height, Maze maze) {
        this.GUI = GUI;
        this.worldwidth = width;
        this.worldheight = height;
        this.maze = maze;
        this.obstacleList = maze.getObstacles();
        this.TOP_LEFT = new Position(1, 1);
        this.BOTTOM_RIGHT = new Position(width, height);
    }

    public World(boolean GUI) {
        this.GUI = GUI;
        this.worldwidth = 100;
        this.worldheight = 100;
        this.maze = null;
        this.obstacleList = new ArrayList<>();
        this.TOP_LEFT = new Position(1, 1);
        this.BOTTOM_RIGHT = new Position(worldwidth, worldheight);
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public int getWorldheight() { return worldheight; }
    public void setWorldheight(int worldheight) { this.worldheight = worldheight; }
    public int getWorldwidth() { return worldwidth; }
    public void setWorldwidth(int worldwidth) { this.worldwidth = worldwidth; }
    public List<Robot> getRobots() { return robots; }
    public void setRobots(List<Robot> robots) { this.robots = robots; }
    public List<Obstacle> getObstacles() { return obstacleList; }
    public void setObstacles(List<Obstacle> obstacles) { this.obstacleList = obstacles; }
    public Robot getCurrentRobot() { return currentRobot; }
    public void setCurrentRobot(Robot currentRobot) { this.currentRobot = currentRobot; }
    public WorldGUI getGui() { return gui; }
    public void setGui(WorldGUI gui) { this.gui = gui; }
    public boolean isGUI() { return GUI; }
    public int getMAX_ROBOTS() { return MAX_ROBOTS; }
    public void setMAX_ROBOTS(int MAX_ROBOTS) { this.MAX_ROBOTS = MAX_ROBOTS; }
    public Position getTOP_LEFT() { return TOP_LEFT; }
    public Position getBOTTOM_RIGHT() { return BOTTOM_RIGHT; }
    public Maze getMaze() { return maze; }
    public int getWorldname() {return worldname;}

    // Methods required by other classes
    public List<Robot> getBots() {
        return robots;
    }
    public void setCurrentRobotByName(String name) {
        for (Robot robot : robots) {
            if (robot.getName().equals(name)) {
                this.currentRobot = robot;
                break;
            }
        }
    }
    public void deleteDeadBots() {
        robots.removeIf(robot -> robot.getStatus() == OperationalStatus.DEAD);
    }
    public boolean isLaunchAllowed(Position pos) {
        // Check if the position is within the world boundaries and not obstructed
        return pos.getX() > 0 && pos.getX() <= worldwidth && pos.getY() > 0 && pos.getY() <= worldheight && !isMovementObstructed(pos);
    }
    public UpdateResponse updatePosition(int steps) {
        if (currentRobot == null) return UpdateResponse.FAILURE_OBSTRUCTED;
        // Update the robot's position based on its current direction and the number of steps
        int newX = currentRobot.getPosition().getX();
        int newY = currentRobot.getPosition().getY();
        switch (currentRobot.getCurrentDirection()) {
            case NORTH -> newY -= steps;
            case SOUTH -> newY += steps;
            case EAST -> newX += steps;
            case WEST -> newX -= steps;
        }
        Position newPosition = new Position(newX, newY);
        // Check for pit first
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
    public boolean isMovementObstructed(Position pos) {
        // Only mountains obstruct movement
        for (Obstacle obstacle : getObstacles()) {
            if (obstacle.getType() == ObstacleType.MOUNTAIN && obstacle.blocksPosition(pos)) {
                return true;
            }
        }
        return false;
    }
    public void handleCommand(String command) {
        // Handle robot commands (e.g., move, turn, fire)
        if (currentRobot == null) return;
        switch (command) {
            case "MOVE_FORWARD" -> updatePosition(1);
            case "MOVE_BACKWARD" -> updatePosition(-1);
            case "TURN_LEFT" -> currentRobot.setCurrentDirection(currentRobot.getCurrentDirection().turnLeft());
            case "TURN_RIGHT" -> currentRobot.setCurrentDirection(currentRobot.getCurrentDirection().turnRight());
            case "FIRE" -> fireProjectile();
        }
    }
    public void fireProjectile() {
        // Fire a projectile from the current robot's position
        if (currentRobot == null) return;
        Position robotPos = currentRobot.getPosition();
        switch (currentRobot.getCurrentDirection()) {
            case NORTH -> fireAtPosition(new Position(robotPos.getX(), robotPos.getY() - 1));
            case SOUTH -> fireAtPosition(new Position(robotPos.getX(), robotPos.getY() + 1));
            case EAST -> fireAtPosition(new Position(robotPos.getX() + 1, robotPos.getY()));
            case WEST -> fireAtPosition(new Position(robotPos.getX() - 1, robotPos.getY()));
        }
    }
    public void fireAtPosition(Position pos) {
        // Implement projectile firing logic (e.g., check hit, damage)
        for (Obstacle obstacle : obstacleList) {
            if (obstacle.getPosition().equals(pos)) {
                // Hit an obstacle
                // No setStatus method, so just return or remove obstacle if needed
                return;
            }
        }
    }

    public String handleCommandAndGetResponse(String commandJson) {
        // Parse the command JSON and extract command name and arguments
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

    public void addRobot(Robot robot) {
        if (robots == null) {
            robots = new ArrayList<>();
        }
        robots.add(robot);
        robot.setWorld(this);
    }

    public void setName(String name) {
        // Optionally store a name for the world if needed
        // This is a stub for compatibility with persistence logic
    }

    public boolean isNewPositionAllowed(Position pos) {
        return isLaunchAllowed(pos);
    }
}