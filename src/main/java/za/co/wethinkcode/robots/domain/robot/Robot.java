package za.co.wethinkcode.robots.domain.robot;

import jakarta.persistence.*;
import za.co.wethinkcode.robots.domain.model.Position;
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

    @Column(name = "direction")
    private String direction;

    @Column(name = "status")
    private String status;

    @Column(name = "max_shields")
    private int maxShields;

    @Column(name = "max_shots")
    private int maxShots;

    @ManyToOne
    @JoinColumn(name = "world_id", nullable = false)
    private World world;

    public Robot() {}

    public Robot(String name, int x, int y, String direction, String status, int maxShields, int maxShots) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.direction = direction;
        this.status = status;
        this.maxShields = maxShields;
        this.maxShots = maxShots;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Position getPosition() { return new Position(x, y); }
    public void setPosition(Position position) { this.x = position.getX(); this.y = position.getY(); }
    public String getCurrentDirection() { return direction; }
    public void setCurrentDirection(String direction) { this.direction = direction; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getShield() { return maxShields; }
    public void setShield(int shields) { this.maxShields = shields; }
    public int getShots() { return maxShots; }
    public void setShots(int shots) { this.maxShots = shots; }
    public World getWorld() { return world; }
    public void setWorld(World world) { this.world = world; }
}