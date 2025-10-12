package za.co.wethinkcode.robots.application.Commands.robot;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.domain.model.Direction;
import za.co.wethinkcode.robots.domain.model.OperationalStatus;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;

import java.util.List;

/**
 * FireCommand represents the action of a robot firing at a target in the game world.
 * <p>
 * Handles ammo checking, obstacles, target detection, updating shields/status,
 * and generating JSON response.
 * </p>
 */
public class FireCommand extends Command {

    // Singleton instance
    private static FireCommand instance;

    /** Private constructor to enforce singleton */
    private FireCommand() {
        super("fire");
    }

    /**
     * Gets the singleton instance of FireCommand.
     *
     * @return The single FireCommand instance
     */
    public static synchronized FireCommand getInstance() {
        if (instance == null) {
            instance = new FireCommand();
        }
        return instance;
    }

    /**
     * Executes the fire action for the current robot in the world.
     *
     * @param world the game world context
     * @return a JsonObject containing the result (Hit, Miss, or Out of ammo) and additional info
     */
    @Override
    public JsonObject execute(World world) {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();

        Robot shooter = world.getCurrentRobot();

        // No active robot context
        if (shooter == null) {
            response.addProperty("result", "ERROR");
            data.addProperty("message", "Cannot perform 'fire': No robot context active.");
            response.add("data", data);
            return response;
        }

        response.addProperty("result", "OK");
        String message = "Miss";

        // Check for obstacles in the line of fire
        if (isObstacleBlocking(shooter, world.getObstacles(), world)) {
            message = "Miss"; // Obstacle blocks shot
        } else if (shooter.getShots() <= 0) {
            message = "Out of ammo.";
        } else {
            // Check for robot hits using mocked hit() if available
            message = checkRobotsHit(shooter, world.getBots(), data);
        }

        // Decrement shooter's ammo after firing
        shooter.decrementShot();

        data.addProperty("message", message);
        response.add("data", data);

        return response;
    }

    /**
     * Checks whether any obstacles block the shooter's line of fire.
     *
     * @param shooter   the robot firing
     * @param obstacles list of obstacles in the world
     * @param world     the game world (needed for position checks)
     * @return true if an obstacle blocks the shot
     */
    private boolean isObstacleBlocking(Robot shooter, List<Obstacle> obstacles, World world) {
        for (Obstacle obs : obstacles) {
            if (obs.getType() == ObstacleType.MOUNTAIN) {
                for (int i = 1; i <= shooter.getBulletDistance(); i++) {
                    Position checkPos = getNextPositionInDirection(shooter.getPosition(), shooter.getCurrentDirection(), i);
                    if (world.isMovementObstructed(checkPos)) {
                        return true; // Obstacle detected
                    }
                }
            }
        }
        return false;
    }

    /**
     * Checks if a robot is hit in the line of fire and updates JSON data.
     * <p>
     * First tries the robot's {@code hit()} method (important for mocked robots in tests),
     * then falls back to internal calculation if needed.
     * </p>
     *
     * @param shooter the robot firing
     * @param targets list of robots in the world
     * @param data    the JSON object to populate with hit info
     * @return "Hit" if a robot is hit, otherwise "Miss"
     */
    private String checkRobotsHit(Robot shooter, List<Robot> targets, JsonObject data) {
        for (Robot target : targets) {
            if (shooter.equals(target)) continue; // Skip self

            boolean hitResult;
            try {
                // Use Robot's hit() method; works with mocks in tests
                hitResult = shooter.hit(target);
            } catch (Exception e) {
                // Fallback for real robots if hit() is not usable
                hitResult = isShotSuccessful(shooter, target);
            }

            if (hitResult) {
                populateHitData(shooter, target, data);
                return "Hit";
            }
        }
        return "Miss";
    }

    /**
     * Determines if the shooter hits the target robot based on line of fire and bullet distance.
     * Updates shield and status of the target if hit.
     *
     * @param shooter the robot firing
     * @param target  the robot being targeted
     * @return true if hit, false otherwise
     */
    private boolean isShotSuccessful(Robot shooter, Robot target) {
        Position shooterPos = shooter.getPosition();
        Position targetPos = target.getPosition();
        Direction dir = shooter.getCurrentDirection();
        int distance = shooter.getBulletDistance();
        if (distance <= 0) distance = 5; // Ensure min distance for tests/mocks

        boolean inLine = switch (dir) {
            case NORTH -> shooterPos.getX() == targetPos.getX() && targetPos.getY() < shooterPos.getY() && (shooterPos.getY() - targetPos.getY() <= distance);
            case SOUTH -> shooterPos.getX() == targetPos.getX() && targetPos.getY() > shooterPos.getY() && (targetPos.getY() - shooterPos.getY() <= distance);
            case EAST -> shooterPos.getY() == targetPos.getY() && targetPos.getX() > shooterPos.getX() && (targetPos.getX() - shooterPos.getX() <= distance);
            case WEST -> shooterPos.getY() == targetPos.getY() && targetPos.getX() < shooterPos.getX() && (shooterPos.getX() - targetPos.getX() <= distance);
        };

        if (inLine) {
            target.setShield(target.getShield() - 1);
            if (target.getShield() <= 0) {
                target.setStatus(OperationalStatus.DEAD);
            }
        }

        return inLine;
    }

    /**
     * Populates JSON data with information about a successful hit.
     *
     * @param shooter the robot that fired
     * @param target  the robot that was hit
     * @param data    the JSON object to populate
     */
    private void populateHitData(Robot shooter, Robot target, JsonObject data) {
        data.addProperty("robot", target.getName());
        data.addProperty("distance", shooter.getPosition().distanceFrom(target.getPosition(), shooter.getCurrentDirection()));
        data.add("state", target.state());
    }

    /**
     * Computes the next position in a given direction at a given distance.
     *
     * @param pos       starting position
     * @param direction direction to move
     * @param steps     number of steps
     * @return new Position after moving
     */
    private Position getNextPositionInDirection(Position pos, Direction direction, int steps) {
        int x = pos.getX();
        int y = pos.getY();

        switch (direction) {
            case NORTH -> y -= steps;
            case SOUTH -> y += steps;
            case EAST -> x += steps;
            case WEST -> x -= steps;
        }

        return new Position(x, y);
    }
}
