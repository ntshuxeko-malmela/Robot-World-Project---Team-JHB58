package za.co.wethinkcode.robots.domain.robot;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import jakarta.persistence.*;
import za.co.wethinkcode.robots.domain.model.Direction;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.domain.model.OperationalStatus;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.infrastructure.config.Config;

import java.util.Objects;

/**
 * Represents a robot in the world.
 * Uses JPA for persistence and supports shooting, repairing, reloading, and JSON state representation.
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
    private Direction currentDirection;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private OperationalStatus status;

    @Column(name = "shields")
    private int shields;

    @Column(name = "shots")
    private int shots;

    @Column(name = "max_shields")
    private int maxShields;

    @Column(name = "max_shots")
    private int maxShots;

    @Column(name = "type")
    private String type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "world_id", nullable = false)
    private World world;

    @Transient
    private int bulletDistance;

    /** Default constructor required by JPA */
    public Robot() {
        this("Robot", "soldier");
    }

    public Robot(String name, String type) {
        this.name = name;
        this.type = (type != null) ? type : "hitbot";
        this.currentDirection = Direction.NORTH;
        this.x = 0;
        this.y = 0;
        this.status = OperationalStatus.NORMAL;

        switch (this.type) {
            case "sniper" -> { this.maxShots = 1; this.maxShields = 1; }
            case "soldier" -> { this.maxShots = 3; this.maxShields = 3; }
            default -> { this.maxShots = Config.MAX_SHOTS; this.maxShields = Config.MAX_SHIELD; }
        }

        this.shields = this.maxShields;
        this.shots = this.maxShots;
        this.bulletDistance = 6 - this.maxShots;
    }

    public Robot(String name, Direction currentDirection, int x, int y) {
        this(name, "soldier");
        this.currentDirection = currentDirection;
        this.x = x;
        this.y = y;
    }

    // ---------------- Getters & Setters ----------------
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Position getPosition() { return new Position(x, y); }
    public void setPosition(Position pos) { this.x = pos.getX(); this.y = pos.getY(); }

    public Direction getCurrentDirection() { return currentDirection; }
    public void setCurrentDirection(Direction direction) { this.currentDirection = direction; }

    public OperationalStatus getStatus() { return status; }
    public void setStatus(OperationalStatus status) { this.status = status; }

    public int getShield() { return shields; }
    public void setShield(int shields) { this.shields = Math.max(0, Math.min(shields, maxShields)); }

    public int getShots() { return shots; }
    public void setShots(int shots) { this.shots = Math.max(0, Math.min(shots, maxShots)); }

    public int getMaxShield() { return maxShields; }
    public int getMaxShots() { return maxShots; }
    public String getType() { return type; }
    public int getBulletDistance() { return bulletDistance; }

    public World getWorld() { return world; }
    public void setWorld(World world) { this.world = world; }

    // ---------------- Business Logic ----------------
    public void decrementShot() { if (shots > 0) shots--; }
    public boolean reload() { if (shots < maxShots) { shots = maxShots; status = OperationalStatus.NORMAL; return true; } return false; }
    public boolean repair() { if (shields < maxShields) { shields = maxShields; status = OperationalStatus.NORMAL; return true; } return false; }
    public void updateDirection(boolean turnRight) { currentDirection = turnRight ? currentDirection.turnRight() : currentDirection.turnLeft(); }

    // ---------------- Shooting Logic ----------------
    public boolean hit(Robot target) {
        if (shots <= 0) return false;
        decrementShot();
        boolean hitResult;
        switch (currentDirection) {
            case NORTH -> hitResult = target.gotHit(Direction.NORTH, this);
            case SOUTH -> hitResult = target.gotHit(Direction.SOUTH, this);
            case EAST -> hitResult = target.gotHit(Direction.EAST, this);
            case WEST -> hitResult = target.gotHit(Direction.WEST, this);
            default -> hitResult = false;
        }
        return hitResult;
    }

    private boolean gotHit(Direction bulletDir, Robot shooter) {
        int dx = this.x - shooter.getPosition().getX();
        int dy = this.y - shooter.getPosition().getY();

        boolean isHit = switch (bulletDir) {
            case NORTH -> dx == 0 && dy < 0 && Math.abs(dy) <= shooter.getBulletDistance();
            case SOUTH -> dx == 0 && dy > 0 && dy <= shooter.getBulletDistance();
            case EAST -> dy == 0 && dx > 0 && dx <= shooter.getBulletDistance();
            case WEST -> dy == 0 && dx < 0 && Math.abs(dx) <= shooter.getBulletDistance();
        };

        if (isHit) {
            if (shields <= 0) {
                status = OperationalStatus.DEAD;
            } else {
                shields--;
            }
        }

        return isHit;
    }

    // ---------------- JSON Representation ----------------

    /**
     * Returns the current state of the robot as a JSON object.
     * @return JsonObject representing robot state
     */
    public JsonObject state() {
        JsonObject state = new JsonObject();
        JsonArray posArray = new JsonArray();
        posArray.add(x);
        posArray.add(y);
        state.add("position", posArray);
        state.addProperty("make", type);
        state.addProperty("direction", currentDirection.toString());
        state.addProperty("shields", shields);
        state.addProperty("shots", shots);
        state.addProperty("status", status.toString());
        return state;
    }

    // ---------------- Equality & HashCode ----------------

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Robot other)) return false;
        return name.equals(other.getName());
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    // ---------------- ToString ----------------

    @Override
    public String toString() {
        return "Robot{" +
                "name='" + name + '\'' +
                ", position=" + getPosition() +
                ", direction=" + currentDirection +
                ", status=" + status +
                ", shields=" + shields +
                ", shots=" + shots +
                ", type='" + type + '\'' +
                '}';
    }
}

