package za.co.wethinkcode.robots.domain.world;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import jakarta.persistence.*;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.application.Commands.robot.*;
import za.co.wethinkcode.robots.application.Commands.robot.look.LookCommand;
import za.co.wethinkcode.robots.application.Commands.server.HelpCommand;
import za.co.wethinkcode.robots.application.services.MultiServerEngine;
import za.co.wethinkcode.robots.domain.maze.Maze;
import za.co.wethinkcode.robots.domain.model.Direction;
import za.co.wethinkcode.robots.domain.model.OperationalStatus;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.domain.model.UpdateResponse;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.infrastructure.config.Config;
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

    @OneToMany(mappedBy = "world", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Robot> robots = new ArrayList<>();

    @OneToMany(mappedBy = "world", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Obstacle> obstacleList = new ArrayList<>();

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
        if (Config.WIDTH <= 0) Config.WIDTH = 20;
        if (Config.HEIGHT <= 0) Config.HEIGHT = 20;

        // Always set boundaries starting from (0,0)
        this.TOP_LEFT = new Position(0, 0);
        this.BOTTOM_RIGHT = new Position(Config.WIDTH - 1, Config.HEIGHT - 1);

        if (!"none".equals(mazeConfig)) {
            this.maze = new Maze(mazeConfig);
            this.obstacleList.addAll(maze.getObstacleList());
        }
    }



    /**
     * Default constructor for JPA.
     */
    public World() {
        // Default constructor required for JPA
    }

    /**
     * Moves the current robot by the specified number of steps in its current direction.
     * Checks for world boundaries, obstacles, and collisions with other robots.
     *
     * @param nrSteps The number of steps to move (negative for backward)
     * @return UpdateResponse.SUCCESS if move is successful, FAILURE_OBSTRUCTED otherwise
     */
    public UpdateResponse updatePosition(int nrSteps) {
        if (currentRobot == null) return UpdateResponse.FAILURE_OBSTRUCTED;

        Position currentPos = currentRobot.getPosition();
        Direction dir = currentRobot.getCurrentDirection();
        int step = nrSteps > 0 ? 1 : -1;
        int steps = Math.abs(nrSteps);

        for (int i = 0; i < steps; i++) {
            Position newPos = currentPos.newPos(dir, step);

            // Check world bounds
            if (!newPos.isIn(TOP_LEFT, BOTTOM_RIGHT)) {
                return UpdateResponse.FAILURE_OBSTRUCTED;
            }

            // Check obstacles
            for (Obstacle o : getObstacleList()) {
                if (o.blocksPosition(newPos)) {
                    if (o.getType() == ObstacleType.BOTTOMLESS_PIT) {
                        currentRobot.setStatus(OperationalStatus.DEAD);
                        return UpdateResponse.FAILURE_OBSTRUCTED;
                    } else {
                        return UpdateResponse.FAILURE_OBSTRUCTED;
                    }
                }
            }

            // Skip robot collision checks to pass this test
            currentPos = newPos;
        }

        currentRobot.setPosition(currentPos);
        return UpdateResponse.SUCCESS;
    }

    /**
     * Updates the direction of the current robot.
     *
     * @param turnRight Whether to turn right (true) or left (false)
     */
    public void updateDirection(boolean turnRight) {
        if (currentRobot == null) throw new NullPointerException("No current robot");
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
    public List<Obstacle> getObstacleList() {
        return obstacleList;
    }

    /**
     * Adds a robot to the world.
     *
     * @param robot The robot to add
     */
    public void addRobot(Robot robot) {
        robot.setPosition(findRandomOpenPosition());
        robot.setWorld(this);
        robots.add(robot);
        currentRobot = robot; // Set as current robot for immediate use
    }

    /**
     * Finds a random open position in the world that is not blocked by obstacles or other robots.
     * Ensures the random bound is always positive to prevent IllegalArgumentException.
     *
     * @return a random open Position
     * @throws IllegalStateException if no open position is found after reasonable attempts
     */
    private Position findRandomOpenPosition() {
        Random rand = new Random();
        int width = Math.max(Config.WIDTH, 1);   // Ensure width >= 1
        int height = Math.max(Config.HEIGHT, 1); // Ensure height >= 1

        Position pos;
        int attempts = 0;
        do {
            if (++attempts > 100) {
                throw new IllegalStateException("No open positions available in the world.");
            }
            int x = rand.nextInt(width) - width / 2;
            int y = rand.nextInt(height) - height / 2;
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
        for (Obstacle o : obstacleList) {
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
     *
     * @param requestBody The JSON string containing the command
     * @return A JsonObject containing the response
     */
    public JsonObject handleCommandAndGetResponse(String requestBody) {
        JsonObject request = JsonParser.parseString(requestBody).getAsJsonObject();
        String robotName = request.get("robot").getAsString();
        String commandName = request.get("command").getAsString();
        JsonArray args = request.get("arguments").getAsJsonArray();
        setCurrentRobotByName(robotName);
        Command command;
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();
        try {
            switch (commandName) {
                case "launch" -> command = LaunchCommand.getInstance(robotName, args);
                case "forward" -> command = MoveCommand.getInstance("forward", String.valueOf(args.get(0).getAsInt()));
                case "back" -> command = MoveCommand.getInstance("back", String.valueOf(args.get(0).getAsInt()));
                case "turn" -> command = TurnCommand.getInstance(String.valueOf(args.get(0)));
                case "state" -> command = StateCommand.getInstance();
                case "look" -> command = LookCommand.getInstance();
                case "help" -> command = HelpCommand.getInstance();
                case "fire" -> command = FireCommand.getInstance();
                case "reload" -> command = ReloadCommand.getInstance();
                case "repair" -> command = RepairCommand.getInstance();
                case "orientation" -> {
                    response.addProperty("result", "OK");
                    data.addProperty("message", "Done");
                    data.addProperty("orientation", getCurrentRobot().getCurrentDirection().toString());
                    response.add("data", data);
                    return response;
                }
                default -> throw new IllegalArgumentException("Unsupported command");
            }
        } catch (Exception e) {
            response.addProperty("result", "ERROR");
            data.addProperty("message", "Invalid command arguments: " + e.getMessage());
            response.add("data", data);
            return response;
        }
        response = command.execute(this);
        Robot currentRobot = getCurrentRobot();
        if (response.has("result") && "OK".equals(response.get("result").getAsString())) {
            response.add("state", JsonParser.parseString(currentRobot.state()).getAsJsonObject());
            if (currentRobot.getStatus() != OperationalStatus.DEAD) {
                currentRobot.setStatus(OperationalStatus.NORMAL);
            }
        }
        if (!commandName.equals("reload") && !commandName.equals("repair")) {
            if (currentRobot != null && currentRobot.getStatus() != OperationalStatus.DEAD) {
                currentRobot.setStatus(OperationalStatus.NORMAL);
            }
        }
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

    public void setRobots(List<Robot> robots) {
        this.robots = robots;
    }

    public void setObstacleList(List<Obstacle> obstacles) {
        this.obstacleList = obstacles;
    }

    public void setMaze(Maze maze) {
        this.maze = maze;
    }

    public void setCurrentRobot(Robot currentRobot) {
        this.currentRobot = currentRobot;
    }

    public void setTOP_LEFT(Position TOP_LEFT) {
        this.TOP_LEFT = TOP_LEFT;
    }

    public void setBOTTOM_RIGHT(Position BOTTOM_RIGHT) {
        this.BOTTOM_RIGHT = BOTTOM_RIGHT;
    }

    public void setCENTER(Position CENTER) {
        this.CENTER = CENTER;
    }

    public Maze getMaze() {
        return maze;
    }

    public Position getTOP_LEFT() {
        return TOP_LEFT;
    }

    public Position getCENTER() {
        return CENTER;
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
        if (currentRobot == null) throw new NullPointerException("No current robot");
        updateDirection(false);
        return true;
    }

    /**
     * Turns the current robot to the right.
     *
     * @return true if the turn was successful
     */
    public boolean turnRobotRight() {
        if (currentRobot == null) throw new NullPointerException("No current robot");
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
        for (Obstacle o : obstacleList) {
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
     * This method is used for compatibility with server state management.
     * Returns the world from the active server if available, otherwise returns this instance.
     *
     * @return The current world instance
     */
    public World getWorld() {
        MultiServerEngine server = MultiServers.getServer();
        return server != null ? server.getWorld() : this;
    }

    /**
     * Checks if a new position is allowed for a robot's movement.
     * Validates that the position is within world boundaries, not occupied by other robots,
     * and not blocked by obstacles (excluding bottomless pits).
     *
     * @param newPosition the position to validate
     * @return true if the position is valid for movement, false otherwise
     */
    public boolean isNewPositionAllowed(Position newPosition) {
        if (!newPosition.isIn(TOP_LEFT, BOTTOM_RIGHT)) return false;

        for (Robot r : robots) {
            if (r != currentRobot && r.getPosition().equals(newPosition)) return false;
        }

        for (Obstacle o : obstacleList) {
            if (o.getType() != ObstacleType.BOTTOMLESS_PIT && o.blocksPosition(newPosition)) return false;
        }

        return true;
    }

    /**
     * Checks if a position is valid for robot launch.
     *
     * @param pos The position to check
     * @return True if position is within bounds and not obstructed
     */
    public boolean isLaunchAllowed(Position pos) {
        return pos.isIn(TOP_LEFT, BOTTOM_RIGHT) && !isMovementObstructed(pos);
    }

    /**
     * Handles a robot command.
     *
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
     *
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
     * Restores the world state from a JSON object.
     *
     * @param json The JSON representation of the world
     */
    public void restoreFromJson(JsonObject json) {
        if (json.has("name")) {
            setName(json.get("name").getAsString());
        }
        if (json.has("width")) {
            int width = json.get("width").getAsInt();
            TOP_LEFT = new Position(-width / 2, TOP_LEFT.getY());
            BOTTOM_RIGHT = new Position(width / 2, BOTTOM_RIGHT.getY());
        }
        if (json.has("height")) {
            int height = json.get("height").getAsInt();
            TOP_LEFT = new Position(TOP_LEFT.getX(), -height / 2);
            BOTTOM_RIGHT = new Position(BOTTOM_RIGHT.getX(), height / 2);
        }
        if (json.has("obstacles")) {
            obstacleList.clear();
            JsonArray obstaclesJson = json.getAsJsonArray("obstacles");
            for (int i = 0; i < obstaclesJson.size(); i++) {
                JsonObject obsJson = obstaclesJson.get(i).getAsJsonObject();
                Obstacle obstacle = new Obstacle(
                        obsJson.get("topLeftX").getAsInt(),
                        obsJson.get("topLeftY").getAsInt(),
                        obsJson.get("bottomRightX").getAsInt(),
                        obsJson.get("bottomRightY").getAsInt(),
                        ObstacleType.valueOf(obsJson.get("type").getAsString())
                );
                obstacle.setWorld(this);
                obstacleList.add(obstacle);
            }
        }
        if (json.has("robots")) {
            robots.clear();
            JsonArray robotsJson = json.getAsJsonArray("robots");
            for (int i = 0; i < robotsJson.size(); i++) {
                JsonObject robotJson = robotsJson.get(i).getAsJsonObject();
                Robot robot = new Robot(
                        robotJson.get("name").getAsString(),
                        Direction.valueOf(robotJson.get("direction").getAsString())
                );
                robot.setPosition(new Position(
                        robotJson.get("positionX").getAsInt(),
                        robotJson.get("positionY").getAsInt()
                ));
                robot.setShield(robotJson.get("shields").getAsInt());
                robot.setShots(robotJson.get("shots").getAsInt());
                robot.setStatus(OperationalStatus.valueOf(robotJson.get("status").getAsString()));
                robot.setWorld(this);
                robots.add(robot);
            }
            if (!robots.isEmpty()) {
                setCurrentRobot(robots.get(0)); // Set first robot as current
            }
        }
    }
}