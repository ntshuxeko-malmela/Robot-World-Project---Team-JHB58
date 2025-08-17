package za.co.wethinkcode.robots.domain.obstacle;

import jakarta.persistence.*;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.domain.world.World;

@Entity
@Table(name = "obstacles")
public class Obstacle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "x1")
    private int x1;

    @Column(name = "y1")
    private int y1;

    @Column(name = "x2")
    private int x2;

    @Column(name = "y2")
    private int y2;

    @Enumerated(EnumType.STRING)
    @Column(name = "type")
    private ObstacleType type;

    @ManyToOne
    @JoinColumn(name = "world_id", nullable = false)
    private World world;

    public Obstacle() {}

    public Obstacle(int x1, int y1, int x2, int y2, ObstacleType type) {
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
        this.type = type;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Position getTopLeft() { return new Position(x1, y1); }
    public void setTopLeft(Position topLeft) { this.x1 = topLeft.getX(); this.y1 = topLeft.getY(); }
    public Position getBottomRight() { return new Position(x2, y2); }
    public void setBottomRight(Position bottomRight) { this.x2 = bottomRight.getX(); this.y2 = bottomRight.getY(); }
    public ObstacleType getType() { return type; }
    public void setType(ObstacleType type) { this.type = type; }
    public World getWorld() { return world; }
    public void setWorld(World world) { this.world = world; }
}