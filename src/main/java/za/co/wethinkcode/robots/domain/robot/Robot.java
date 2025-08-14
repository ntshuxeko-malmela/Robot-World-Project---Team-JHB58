package za.co.wethinkcode.robots.domain.robot;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.domain.model.Direction;
import za.co.wethinkcode.robots.domain.model.OperationalStatus;
import za.co.wethinkcode.robots.domain.model.Position;
import java.util.Objects;
import static za.co.wethinkcode.robots.domain.model.Direction.*;
import static za.co.wethinkcode.robots.domain.model.OperationalStatus.*;

/**
 * The Robot class represents a robot in the world.
 * It contains information about the robot's position, direction, status, and other attributes.
 */
public class Robot {

    private Position position;
    private Direction currentDirection;
    private OperationalStatus status;
    private String name;
    private int shield;
    private int maxShots;
    private int maxShields;
    private int shots;
    private final RobotType type;
    private final int bulletDistance;


    public Robot(String name, String type){
        this(name, RobotType.fromString(type));
    }

    /**
     * Constructor for the Robot class.
     * Initializes the robot's name, type, direction, status, shield, and shots.
     *
     * @param name The name of the robot.
     * @param type The type of the robot.
     */
    public Robot(String name, RobotType type) {
        this.position = new Position(0,0);
        this.name = name;
        this.currentDirection = NORTH;
        this.status = NORMAL;
        this.type = type;
        this.maxShots = type.getDefaultShots();
        this.maxShields = type.getDefaultShields();
        this.bulletDistance = 6 - maxShots;
        this.shots = maxShots;
        this.shield = maxShields;
    }

    /**
     *  Constructor for the Robot class.
     *  Initializes the robot's name, type, direction, status, shield, and shots.
     *
     * @param name The name of the robot.
     * @param type The type of the robot.
     * @param shield The number of shields the robot has.
     * @param shots The number of shots the robot has.
     */
    public Robot(String name,String type, int shield, int shots){
        this(name,RobotType.fromString(type),shield,shots);
    }

    public Robot(String name, RobotType type, int shield, int shot) {
        this.position = new Position(0,0);
        this.name = name;
        this.currentDirection = NORTH;
        this.status = NORMAL;
        this.type = type;
        this.shots = shot;
        this.shield = shield;
        this.bulletDistance = 6 - maxShots;

    }

    /**
     * Default constructor for the Robot class.
     * Initializes the robot's name, type, direction, status, shield, and shots.
     */
    public Robot(){
        this("Robot",RobotType.SOLDIER);
    }

    /**
     * Gets the distance that the bullet can travel.
     * @return The distance the bullet can travel.
     */
    public int getBulletDistance() {
        return bulletDistance;
    }

    /**
     * Gets the robot's type.
     * @return The type of the robot.
     */

    public RobotType getType(){
        return type;
    }

    /**
     * Gets the robot's current status.
     *
     * @return The operational status of the robot.
     */
    public OperationalStatus getStatus() {
        return this.status;
    }

    /**
     * Gets the robot's current shots level.
     *
     * @return The shots level of the robot.
     */
    public int getShots() {
        return shots;
    }


    /**
     * Decrements robot's shots by 1
     */
    public void  decrementShot(){
        if (shots > 0) shots--;
    }
    /**
     * Gets the robot's current direction.
     *
     * @return The current direction of the robot.
     */
    public Direction getCurrentDirection() {
        return this.currentDirection;
    }

    public void setCurrentDirection(Direction currentDirection) {
        this.currentDirection = currentDirection;
    }

    /**
     * Updates the robot's direction based on whether it turns right or left.
     *
     * @param turnRight True if the robot turns right, false if it turns left.
     */
    public void updateDirection(boolean turnRight) {
        this.currentDirection = calculateDirection(turnRight);
    }

private Direction calculateDirection(boolean turnRight) {
    Direction currentDirection = getCurrentDirection();
    return switch (currentDirection) {
        case NORTH -> handleNorth(turnRight);
        case EAST -> handleEast(turnRight);
        case SOUTH -> handleSouth(turnRight);
        case WEST -> handleWest(turnRight);
    };
}

private Direction handleNorth(boolean turnRight) {
    return turnRight ? Direction.EAST : Direction.WEST;
}

private Direction handleEast(boolean turnRight) {
    return turnRight ? Direction.SOUTH : Direction.NORTH;
}

private Direction handleSouth(boolean turnRight) {
    return turnRight ? Direction.WEST : Direction.EAST;
}

private Direction handleWest(boolean turnRight) {
    return turnRight ? Direction.NORTH : Direction.SOUTH;
}

    /**
     * Returns a string representation of the robot's current state.
     * @return A string representation of the robot's position, direction, shields, shots, and status.
     */
    @Override
    public String toString() {
        return "{ 'position':[" + this.position.getX() + ", " + this.position.getY() + "]," +
                "'direction': " + this.currentDirection + ", " + "'shields': " + this.shield
                + ", 'shots': " + this.shots + ", 'status': " + this.status + " }";
    }

    /**
     * Gets the robot's current position.
     * @return The current position of the robot.
     */
    public Position getPosition() {
        return this.position;
    }

    /**
     * Sets the robot's position.
     * @param status The new operational status of the robot.
     */
    public void setStatus(OperationalStatus status) {
        this.status = status;

    }

    /**
     * Gets the robot's name.
     * @return The name of the robot.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the robot's position.
     * @param pos The new position of the robot.
     */
    public void setPosition(Position pos) {
        this.position = pos;
    }

    /**
     * Checks if robot hits another robot and updates the state.
     * @param targetRobot Another robot instance.
     * @return Boolean whether robot was hit.
     */
    public boolean hit(Robot targetRobot) {
        boolean result ;
        if (shots <= 0) return false;
        result = switch (currentDirection) {
            case NORTH -> targetRobot.gotHit(NORTH, this);
            case EAST -> targetRobot.gotHit(EAST, this);
            case SOUTH -> targetRobot.gotHit(SOUTH, this);
            case WEST -> targetRobot.gotHit(WEST, this);
        };
        return result;
    }

    /**
     * updates state robot was hit.
     */
    private boolean gotHit(Direction direction, Robot bullet) {
        System.out.println(bullet.bulletDistance);
        boolean isHit = switch (direction) {
            case NORTH -> isHitFromNorth(bullet);
            case SOUTH -> isHitFromSouth(bullet);
            case EAST -> isHitFromEast(bullet);
            case WEST -> isHitFromWest(bullet);
        };
        if (isHit) {
            decrementShield();
        }
        return isHit;
    }

    private boolean isHitFromNorth(Robot bullet){
        return (this.position.getY() < bullet.position.getY())&& (this.position.getY() >= bullet.position.getY() - bullet.bulletDistance) && this.position.getX() == bullet.position.getX();
    }

    private boolean isHitFromSouth(Robot bullet){
        return (this.position.getY() > bullet.position.getY())&& (this.position.getY() <= bullet.position.getY() + bullet.bulletDistance) && this.position.getX() == bullet.position.getX();
    }

    private boolean isHitFromEast(Robot bullet){
        return (this.position.getX() > bullet.position.getX()) && (this.position.getX() <= bullet.position.getX() + bullet.bulletDistance) && this.position.getY() == bullet.position.getY();
    }

    private boolean isHitFromWest(Robot bullet){
        return (this.position.getX() < bullet.position.getX())&& (this.position.getX() >= bullet.position.getX() - bullet.bulletDistance) && this.position.getY() == bullet.position.getY();
    }

    public void decrementShield(){
        if (shield > 0) {
            shield--;
            if (shield <= 0) {
                this.status = DEAD;
            }
        }
    }

    /**
     * Gets the robot's state as a JSON object.
     * @return A JSON object representing the robot's state.
     */
    public JsonObject state() {
        JsonObject state = new JsonObject();
        JsonArray position = new JsonArray();
        position.add(this.position.getX());
        position.add(this.position.getY());
        state.add("position", position);
        state.addProperty("make", type.toString());
        state.addProperty("direction", currentDirection.toString());
        state.addProperty("shields", Integer.parseInt(String.valueOf(shield)));
        state.addProperty("shots", Integer.parseInt(String.valueOf(shots)));
        state.addProperty("status", status.toString());

        return state;
    }

    /**
     * Reloads the robot's shots.
     * It sets the status to RELOAD, sends a reload message to the server,
     * waits for a specified duration, and then resets the status to NORMAL.
     *
     * @return true if the reload was successful.
     */
    public boolean reload(){
        setStatus(RELOAD);
        shots = maxShots;
        return true;
    }

    /**
     * Repairs the robot's shields.
     * It sets the status to REPAIR, sends a repair message to the server,
     * waits for a specified duration, and then resets the status to NORMAL.
     *
     * @return true if the repair was successful.
     */
    public boolean repair(){
        setStatus(REPAIR);
        shield = maxShields;
        return true;
    }


    /**
     * Sets the robot's name.
     * @param name The new name of the robot.
     */
    public void setName(String name) {
        this.name = name;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Robot other = (Robot) obj;
        return Objects.equals(this.name, other.getName());
    }

    /**
     * Generates a hash code for the robot based on its name.
     *
     * @return The hash code of the robot.
     */
    @Override
    public int hashCode() {
        return Objects.hash(name);
    }


    public int getShield() {
        return shield;
    }

    public void setShield(int shield) {
        this.shield = shield;
    }

    public int getMaxShots() {
        return maxShots;
    }

    public void setMaxShots(int maxShots) {
        this.maxShots = maxShots;
    }

    public int getMaxShields() {
        return maxShields;
    }

    public void setMaxShields(int maxShields) {
        this.maxShields = maxShields;
    }

    public void setShots(int shots) {
        this.shots = shots;
    }
}
