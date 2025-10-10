package za.co.wethinkcode.robots.domain.robot;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import jakarta.persistence.*;
import za.co.wethinkcode.robots.domain.model.Direction;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.domain.model.OperationalStatus;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.infrastructure.config.Config;

/**
 * Represents a robot entity in the game world with position, direction, and operational capabilities.
 * This class is mapped to the "robots" database table using JPA annotations.
 */
@Entity
@Table(name = "robots")
public class Robot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Column(name = "x")
    private int x;

    @Column(name = "y")
    private int y;

    @Enumerated(EnumType.STRING)
    @Column(name = "direction")
    private Direction direction;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private OperationalStatus status;

    @Column(name = "shields")
    private int shields;

    @Column(name = "shots")
    private int shots;

    @Column(name = "max_shields")
    private final int maxShields;

    @Column(name = "max_shots")
    private final int maxShots;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "world_id", nullable = false)
    private World world;

    /**
     * Default constructor required by JPA.
     */
    public Robot() {
        this.maxShields = Config.MAX_SHIELD;
        this.maxShots = Config.MAX_SHOTS;
        this.shields = this.maxShields;
        this.shots = this.maxShots;
    }

    /**
     * Constructs a new Robot with specified parameters.
     * @param name The unique name of the robot
     * @param x The x-coordinate position
     * @param y The y-coordinate position
     * @param direction The facing direction
     * @param status The operational status
     * @param maxShields The maximum shield capacity
     * @param maxShots The maximum shot capacity
     */
    public Robot(String name, int x, int y, Direction direction, OperationalStatus status, int maxShields, int maxShots) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.direction = direction;
        this.status = status;
        this.maxShields = maxShields != 0 ? maxShields : Config.MAX_SHIELD;
        this.maxShots = maxShots != 0 ? maxShots : Config.MAX_SHOTS;
        this.shields = this.maxShields;
        this.shots = this.maxShots;
    }

    /**
     * Constructs a new Robot with default status and capacities at specified position.
     * @param name The unique name of the robot
     * @param direction The facing direction
     * @param x The x-coordinate position
     * @param y The y-coordinate position
     */
    public Robot(String name, Direction direction, int x, int y) {
        this.name = name;
        this.direction = direction;
        this.x = x;
        this.y = y;
        this.status = OperationalStatus.NORMAL;
        this.maxShields = Config.MAX_SHIELD;
        this.maxShots = Config.MAX_SHOTS;
        this.shields = this.maxShields;
        this.shots = this.maxShots;
    }

    /**
     * Constructs a new Robot with default position (0,0), status and capacities.
     * @param name The unique name of the robot
     * @param direction The facing direction
     */
    public Robot(String name, Direction direction) {
        this(name, direction, 0, 0);
    }

    /**
     * Constructs a new Robot with specified name and type.
     * @param name The unique name of the robot
     * @param type The type of the robot (e.g., "sniper")
     */
    public Robot(String name, String type) {
        this.name = name;
        this.direction = Direction.NORTH; // Default direction
        this.x = 0;
        this.y = 0;
        this.status = OperationalStatus.NORMAL;
        this.maxShields = Config.MAX_SHIELD;
        this.maxShots = Config.MAX_SHOTS;
        this.shields = this.maxShields;
        this.shots = this.maxShots;
    }

    /**
     * Returns the current operational state as a JSON string.
     * @return JSON string representation of the robot's state
     */
    public String state() {
        JsonObject state = new JsonObject();
        state.add("position", JsonParser.parseString("[" + x + "," + y + "]"));
        state.addProperty("direction", direction.toString());
        state.addProperty("shields", shields);
        state.addProperty("shots", shots);
        state.addProperty("status", status.toString());
        return state.toString();
    }

    /**
     * Returns the type of the robot.
     * @return The robot type
     */
    public String getType() {
        return "default";
    }

    /**
     * Decrements the shot count by one if available.
     */
    public void decrementShot() {
        if (shots > 0) {
            shots--;
        }
    }

    /**
     * Gets the maximum bullet travel distance.
     * @return The bullet distance
     */
    public int getBulletDistance() {
        return 10;
    }

    /**
     * Attempts to repair the robot by restoring shields.
     * @return true if repair was successful, false if already at max shields
     */
    public boolean repair() {
        if (shields < maxShields) {
            shields = maxShields;
            status = OperationalStatus.NORMAL;
            return true;
        }
        return false;
    }

    /**
     * Attempts to reload the robot's shots.
     * @return true if reload was successful, false if already at max shots
     */
    public boolean reload() {
        if (shots < maxShots) {
            shots = maxShots;
            status = OperationalStatus.NORMAL;
            return true;
        }
        return false;
    }

    /**
     * Checks if this robot hits another robot in its firing path.
     * @param robot The target robot
     * @return true if the target is hit, false otherwise
     */
    public boolean hit(Robot robot) {
        if (shots <= 0 || robot == this) {
            return false;
        }
        Position shooterPos = getPosition();
        Position targetPos = robot.getPosition();
        int distance = shooterPos.distanceFrom(targetPos, direction);
        if (distance <= getBulletDistance() && distance > 0) {
            switch (direction) {
                case NORTH:
                    return shooterPos.getX() == targetPos.getX() && shooterPos.getY() > targetPos.getY();
                case SOUTH:
                    return shooterPos.getX() == targetPos.getX() && shooterPos.getY() < targetPos.getY();
                case EAST:
                    return shooterPos.getY() == targetPos.getY() && shooterPos.getX() < targetPos.getX();
                case WEST:
                    return shooterPos.getY() == targetPos.getY() && shooterPos.getX() > targetPos.getX();
                default:
                    return false;
            }
        }
        return false;
    }

    /**
     * Updates the robot's direction based on turn.
     * @param turnRight True to turn right, false to turn left
     */
    public void updateDirection(boolean turnRight) {
        direction = turnRight ? direction.turnRight() : direction.turnLeft();
    }

    /**
     * Gets the database ID.
     * @return The ID
     */
    public Integer getId() { return id; }

    /**
     * Sets the database ID.
     * @param id The ID to set
     */
    public void setId(Integer id) { this.id = id; }

    /**
     * Gets the robot's name.
     * @return The name
     */
    public String getName() { return name; }

    /**
     * Sets the robot's name.
     * @param name The name to set
     */
    public void setName(String name) { this.name = name; }

    /**
     * Gets the current position.
     * @return Position object
     */
    public Position getPosition() { return new Position(x, y); }

    /**
     * Sets the current position.
     * @param position The position to set
     */
    public void setPosition(Position position) { this.x = position.getX(); this.y = position.getY(); }

    /**
     * Gets the current facing direction.
     * @return The direction
     */
    public Direction getCurrentDirection() { return direction; }

    /**
     * Sets the current facing direction.
     * @param direction The direction to set
     */
    public void setCurrentDirection(Direction direction) { this.direction = direction; }

    /**
     * Gets the operational status.
     * @return The status
     */
    public OperationalStatus getStatus() { return status; }

    /**
     * Sets the operational status.
     * @param status The status to set
     */
    public void setStatus(OperationalStatus status) { this.status = status; }

    /**
     * Gets the shield capacity.
     * @return The shield value
     */
    public int getShield() { return shields; }

    /**
     * Sets the shield capacity.
     * @param shields The shield value to set
     */
    public void setShield(int shields) { this.shields = Math.max(0, Math.min(shields, maxShields)); }

    /**
     * Gets the shot capacity.
     * @return The shot count
     */
    public int getShots() { return shots; }

    /**
     * Sets the shot capacity.
     * @param shots The shot count to set
     */
    public void setShots(int shots) { this.shots = Math.max(0, Math.min(shots, maxShots)); }

    /**
     * Gets the maximum shield capacity.
     * @return The maximum shield value
     */
    public int getMaxShield() { return maxShields; }

    /**
     * Gets the maximum shot capacity.
     * @return The maximum shot count
     */
    public int getMaxShots() { return maxShots; }

    /**
     * Gets the associated world.
     * @return The World object
     */
    public World getWorld() { return world; }

    /**
     * Sets the associated world.
     * @param world The World object to set
     */
    public void setWorld(World world) { this.world = world; }
}