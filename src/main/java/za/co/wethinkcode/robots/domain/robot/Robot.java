package za.co.wethinkcode.robots.domain.robot;

import jakarta.persistence.*;
import za.co.wethinkcode.robots.domain.model.Direction;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.domain.model.OperationalStatus;
import za.co.wethinkcode.robots.domain.world.World;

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

    @Column(name = "max_shields")
    private int maxShields;

    @Column(name = "max_shots")
    private int maxShots;

    @ManyToOne
    @JoinColumn(name = "world_id", nullable = false)
    private World world;

    /**
     * Default constructor required by JPA.
     */
    public Robot() {}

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
        this.maxShields = maxShields;
        this.maxShots = maxShots;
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
        this.maxShields = 5;
        this.maxShots = 5;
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
     * Returns the current operational state as a string.
     * @return String representation of the status
     */
    public String state() { return status.toString(); }

    /**
     * Returns the type of the robot.
     * @return Default robot type
     */
    public String getType() { return "default"; }

    /**
     * Decrements the shot count (currently unimplemented).
     */
    public void decrementShot() {}

    /**
     * Gets the maximum bullet travel distance.
     * @return Default distance (0)
     */
    public int getBulletDistance() { return 0; }

    /**
     * Attempts to repair the robot.
     * @return Always returns true
     */
    public boolean repair() { return true; }

    /**
     * Attempts to reload the robot's shots.
     * @return Always returns true
     */
    public boolean reload() { return true; }

    /**
     * Checks if this robot hits another robot.
     * @param robot The target robot
     * @return Always returns false
     */
    public boolean hit(Robot robot) { return false; }

    /**
     * Updates the robot's direction based on turn.
     * @param turnRight True to turn right, false to turn left
     */
    public void updateDirection(boolean turnRight) {}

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
    public int getShield() { return maxShields; }

    /**
     * Sets the shield capacity.
     * @param shields The shield value to set
     */
    public void setShield(int shields) { this.maxShields = shields; }

    /**
     * Gets the shot capacity.
     * @return The shot count
     */
    public int getShots() { return maxShots; }

    /**
     * Sets the shot capacity.
     * @param shots The shot count to set
     */
    public void setShots(int shots) { this.maxShots = shots; }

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