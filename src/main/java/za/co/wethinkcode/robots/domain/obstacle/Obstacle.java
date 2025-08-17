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

    @Column(name = "top_left_x")
    private int topLeftX;
    @Column(name = "top_left_y")
    private int topLeftY;
    @Column(name = "bottom_right_x")
    private int bottomRightX;
    @Column(name = "bottom_right_y")
    private int bottomRightY;
    @Column(name = "obstacle_size")
    private int obstacleSize;
    @Enumerated(EnumType.STRING)
    @Column(name = "type")
    private ObstacleType type;
    @Column(name = "name")
    private String name;

    @ManyToOne
    @JoinColumn(name = "world_id")
    private World world;

    public Obstacle() {}

    public Obstacle(int topLeftX, int topLeftY, int bottomRightX, int bottomRightY, ObstacleType type) {
        this.topLeftX = topLeftX;
        this.topLeftY = topLeftY;
        this.bottomRightX = bottomRightX;
        this.bottomRightY = bottomRightY;
        this.obstacleSize = bottomRightX - topLeftX;
        this.type = type;
        this.name = "OBSTACLE";
    }

    public Obstacle(int topLeftX, int topLeftY, int size, ObstacleType type) {
        this.topLeftX = topLeftX;
        this.topLeftY = topLeftY;
        this.obstacleSize = size;
        this.bottomRightX = topLeftX + size;
        this.bottomRightY = topLeftY + size;
        this.type = type;
        this.name = type + " " + size;
    }

    public Position getBottomRight() {
        return new Position(bottomRightX, bottomRightY);
    }

    public Position getPosition() {
        return new Position(topLeftX + obstacleSize, topLeftY + obstacleSize);
    }

    public Position getTopLeft() {
        return new Position(topLeftX, topLeftY);
    }

    public ObstacleType getType() {
        return type;
    }

    public boolean blocksPosition(Position position) {
        return position.getX() >= this.topLeftX && position.getX() <= this.bottomRightX && position.getY() >= this.topLeftY && position.getY() <= this.bottomRightY;
    }

    public boolean blocksPath(Position a, Position b) {
        if (a.getX() == b.getX()) {
            return a.getX() >= this.topLeftX && a.getX() <= this.bottomRightX && ((a.getY() >= this.topLeftY && b.getY() <= this.bottomRightY) || (b.getY() >= this.topLeftY && a.getY() <= this.bottomRightY));
        } else if (a.getY() == b.getY()) {
            return a.getY() >= this.topLeftY && a.getY() <= this.bottomRightY && ((a.getX() >= this.topLeftX && b.getX() <= this.bottomRightX) || (b.getX() >= this.topLeftX && a.getX() <= this.bottomRightX));
        }
        return false;
    }

    public boolean isOverlapping(Obstacle anotherObstacle) {
        for (int x = anotherObstacle.getTopLeft().getX(); x < anotherObstacle.getBottomRight().getX(); x++) {
            for (int y = anotherObstacle.getTopLeft().getY(); y < anotherObstacle.getBottomRight().getY(); y++) {
                if (blocksPosition(new Position(x, y))) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public String toString() {
        Position topLeft = new Position(topLeftX, topLeftY);
        Position bottomRight = new Position(bottomRightX, bottomRightY);
        return type + " : { " + "TopLeft-> " + topLeft + " BottomRight-> " + bottomRight + " } ";
    }

    public String getName() {
        return name;
    }

    public int getTopLeftX() {
        return topLeftX;
    }
    public int getTopLeftY() {
        return topLeftY;
    }
    public int getBottomRightX() {
        return bottomRightX;
    }
    public int getBottomRightY() {
        return bottomRightY;
    }

    public void setWorld(World world) {
        this.world = world;
    }
}