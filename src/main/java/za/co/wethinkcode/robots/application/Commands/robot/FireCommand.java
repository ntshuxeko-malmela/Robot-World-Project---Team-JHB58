package za.co.wethinkcode.robots.application.Commands.robot;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.domain.model.Direction;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;

/**
 * A command that represents a robot firing action in the game world.
 * This command handles the logic for firing a shot, checking for hits on other robots
 * or obstacles, and generating the appropriate response.
 * <p>
 * The command follows the singleton pattern to ensure only one instance exists.
 */
public class FireCommand extends Command {

    private static FireCommand instance;

    /**
     * Private constructor to enforce singleton pattern.
     */
    private FireCommand() {
        super("fire");
    }

    /**
     * Returns the singleton instance of FireCommand.
     *
     * @return the singleton FireCommand instance
     */
    public static synchronized FireCommand getInstance() {
        if (instance == null) instance = new FireCommand();
        return instance;
    }

    /**
     * Executes the fire command for the current robot in the given world.
     * <p>
     * The method checks if there's an active robot, then processes the shot,
     * checking for hits on obstacles or other robots, and returns a JSON response
     * with the result of the action.
     *
     * @param world the game world where the command is executed
     * @return a JsonObject containing the result of the fire command and relevant data
     */
    @Override
    public JsonObject execute(World world) {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();

        Robot currentRobot = world.getCurrentRobot();
        if (currentRobot == null) {
            response.addProperty("result", "ERROR");
            data.addProperty("message", "Cannot perform 'fire': No robot context active.");
            response.add("data", data);
            return response;
        }

        response.addProperty("result", "OK");
        String message = "Miss";
        boolean hitObstacle = checkIfHitObstacle(world, currentRobot);
        if (!hitObstacle) {
            message = processRobotHits(world, currentRobot, data);
        }

        currentRobot.decrementShot();
        data.addProperty("message", message);
        response.add("data", data);
        return response;
    }

    /**
     * Processes potential hits on other robots in the world.
     *
     * @param world the game world
     * @param currentRobot the robot that fired the shot
     * @param data the JsonObject to populate with hit data if applicable
     * @return a message indicating the result ("Hit" or "Miss")
     */
    private String processRobotHits(World world, Robot currentRobot, JsonObject data) {
        String message = "Miss";
        for (Robot robot : world.getBots()) {
            if (currentRobot.equals(robot)) continue;
            message = processRobotHit(currentRobot, robot, data, message);
            if ("Hit".equals(message)) {
                break;
            }
        }
        return message;
    }

    /**
     * Checks if the current robot's shot hits another specific robot.
     *
     * @param currentRobot the robot that fired the shot
     * @param robot the potential target robot
     * @param data the JsonObject to populate with hit data if applicable
     * @param message the current message (will be updated if a hit occurs)
     * @return the updated message ("Hit" if target was hit, otherwise unchanged)
     */
    private String processRobotHit(Robot currentRobot, Robot robot, JsonObject data, String message) {
        if (currentRobot.getShots() > 0) {
            if (currentRobot.hit(robot)) {
                message = "Hit";
                populateHitData(currentRobot, robot, data);
            }
        } else {
            message = "Out of ammo.";
        }
        return message;
    }

    /**
     * Populates the JSON data object with information about a successful hit.
     *
     * @param currentRobot the robot that fired the shot
     * @param robot the robot that was hit
     * @param data the JsonObject to populate with hit data
     */
    private void populateHitData(Robot currentRobot, Robot robot, JsonObject data) {
        data.addProperty("distance", currentRobot.getPosition()
                .distanceFrom(robot.getPosition(), currentRobot.getCurrentDirection()));
        data.addProperty("robot", robot.getName());
        data.add("state", com.google.gson.JsonParser.parseString(robot.state()).getAsJsonObject());
    }

    /**
     * Checks if the current robot's shot hits any obstacles in the world.
     *
     * @param world the game world
     * @param currentRobot the robot that fired the shot
     * @return true if an obstacle was hit, false otherwise
     */
    private boolean checkIfHitObstacle(World world, Robot currentRobot) {
        for (Obstacle obstacle : world.getObstacles()) {
            if (obstacle.getType() == ObstacleType.MOUNTAIN) {
                if (checkObstaclesInDirection(world, currentRobot)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Checks for obstacles in the firing direction of the robot.
     *
     * @param world the game world
     * @param currentRobot the robot that fired the shot
     * @return true if an obstacle is in the line of fire, false otherwise
     */
    private boolean checkObstaclesInDirection(World world, Robot currentRobot) {
        int x = 1, y = 1;
        for (int i = 1; i < currentRobot.getBulletDistance(); i++) {
            switch (currentRobot.getCurrentDirection()) {
                case NORTH -> y = -1;
                case WEST -> x = -1;
                default -> {}
            }
            if (world.isMovementObstructed(new Position(
                    x * i + currentRobot.getPosition().getX(),
                    y * i + currentRobot.getPosition().getY()
            ))) {
                return true;
            }
        }
        return false;
    }
}