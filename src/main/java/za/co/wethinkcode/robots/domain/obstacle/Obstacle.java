package za.co.wethinkcode.robots.domain.obstacle;

import jakarta.persistence.*;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.domain.world.World;

/**
 * Represents an obstacle in the game world that can block robot movement or line of sight.
 * This entity is persisted in the database and can be of different types (e.g., WALL, MOUNTAIN, LAKE).
 */
@Entity
@Table(name = "obstacles")
public class Obstacle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "top_left_x")
    private int topLeftX;

    @Column(name = "top_left_y")
    private int topLeftY;

    @Column(name = "bottom_right_x")
    private int bottomRightX;

    @Column(name = "bottom_right_y")
    private int bottomRightY;

    @Enumerated(EnumType.STRING)
    @Column(name = "type")
    private ObstacleType type;

    @Column(name = "name")
    private String name;

    @ManyToOne
    @JoinColumn(name = "world_id")
    private World world;

    @Transient
    private int obstacleSize;

    public Obstacle() {
        this.obstacleSize = 0;
    }

    public Obstacle(int topLeftX, int topLeftY, int bottomRightX, int bottomRightY, ObstacleType type) {
        this.topLeftX = topLeftX;
        this.topLeftY = topLeftY;
        this.bottomRightX = bottomRightX;
        this.bottomRightY = bottomRightY;
        this.type = type;
        this.obstacleSize = bottomRightX - topLeftX;
        this.name = "OBSTACLE";
    }

    public Obstacle(int topLeftX, int topLeftY, int size, ObstacleType type) {
        this.topLeftX = topLeftX;
        this.topLeftY = topLeftY;
        this.bottomRightX = topLeftX + size;
        this.bottomRightY = topLeftY + size;
        this.type = type;
        this.obstacleSize = size;
        this.name = type + " " + size;
    }

    public Position getTopLeft() { return new Position(topLeftX, topLeftY); }
    public Position getBottomRight() { return new Position(bottomRightX, bottomRightY); }
    public Position getPosition() { return new Position(topLeftX + obstacleSize, topLeftY + obstacleSize); }
    public ObstacleType getType() { return type; }
    public String getName() { return name; }
    public boolean blocksPosition(Position position) {
        return position.getX() >= this.topLeftX && position.getX() <= this.bottomRightX &&
                position.getY() >= this.topLeftY && position.getY() <= this.bottomRightY;
    }
    public boolean blocksPath(Position a, Position b) {
        if (a.getX() == b.getX()) {
            return a.getX() >= this.topLeftX && a.getX() <= this.bottomRightX &&
                    ((a.getY() >= this.topLeftY && b.getY() <= this.bottomRightY) ||
                            (b.getY() >= this.topLeftY && a.getY() <= this.bottomRightY));
        } else if (a.getY() == b.getY()) {
            return a.getY() >= this.topLeftY && a.getY() <= this.bottomRightY &&
                    ((a.getX() >= this.topLeftX && b.getX() <= this.bottomRightX) ||
                            (b.getX() >= this.topLeftX && a.getX() <= this.bottomRightX));
        }
        return false;
    }
    public boolean isOverlapping(Obstacle anotherObstacle) {
        for (int x = anotherObstacle.getTopLeft().getX(); x < anotherObstacle.getBottomRight().getX(); x++) {
            for (int y = anotherObstacle.getTopLeft().getY(); y < anotherObstacle.getBottomRight().getY(); y++) {
                if (blocksPosition(new Position(x, y))) return true;
            }
        }
        return false;
    }
    @Override
    public String toString() {
        return type + " : { TopLeft-> " + getTopLeft() + " BottomRight-> " + getBottomRight() + " } ";
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public void setWorld(World world) { this.world = world; }
    public World getWorld() { return world; }
}
