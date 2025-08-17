package za.co.wethinkcode.robots.domain.robot;

import jakarta.persistence.*;
import za.co.wethinkcode.robots.domain.model.Direction;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.domain.model.OperationalStatus;
import za.co.wethinkcode.robots.domain.world.World;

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

    public Robot() {}

    public Robot(String name, int x, int y, Direction direction, OperationalStatus status, int maxShields, int maxShots) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.direction = direction;
        this.status = status;
        this.maxShields = maxShields;
        this.maxShots = maxShots;
    }

    // Additional constructors as required by LaunchCommand.java
    public Robot(String name, Direction direction, int x, int y) {
        this.name = name;
        this.direction = direction;
        this.x = x;
        this.y = y;
        this.status = OperationalStatus.NORMAL;
        this.maxShields = 5;
        this.maxShots = 5;
    }
    public Robot(String name, Direction direction) {
        this(name, direction, 0, 0);
    }

    // Methods required by other classes
    public String state() { return status.toString(); }
    public String getType() { return "default"; }
    public void decrementShot() {}
    public int getBulletDistance() { return 0; }
    public boolean repair() { return true; }
    public boolean reload() { return true; }
    public boolean hit(Robot robot) { return false; }
    public void updateDirection(boolean turnRight) {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Position getPosition() { return new Position(x, y); }
    public void setPosition(Position position) { this.x = position.getX(); this.y = position.getY(); }
    public Direction getCurrentDirection() { return direction; }
    public void setCurrentDirection(Direction direction) { this.direction = direction; }
    public OperationalStatus getStatus() { return status; }
    public void setStatus(OperationalStatus status) { this.status = status; }
    public int getShield() { return maxShields; }
    public void setShield(int shields) { this.maxShields = shields; }
    public int getShots() { return maxShots; }
    public void setShots(int shots) { this.maxShots = shots; }
    public World getWorld() { return world; }
    public void setWorld(World world) { this.world = world; }
}