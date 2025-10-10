package za.co.wethinkcode.robots.domain.obstacle;

import jakarta.persistence.*;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.domain.world.World;

/**
 * Represents an obstacle in the game world that can block robot movement or line of sight.
 * This entity is persisted in the database and can be of different types (e.g., WALL, MOUNTAIN).
 *
 * <p>Obstacles are rectangular in shape and defined by their top-left and bottom-right coordinates.
 * They can be created with either explicit coordinates or a center position and size.</p>
 *
 * <p>This class provides methods to check for position blocking, path blocking, and overlap detection.</p>
 *
 * @Entity indicates this class is a JPA entity
 * @Table specifies the database table name for storing obstacles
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
    private ObstacleType type;

    @ManyToOne
    @JoinColumn(name = "world_id")
    private World world;

    /**
     * Default constructor for JPA.
     */
    public Obstacle() {
    }

    /**
     * Constructs an obstacle with specified coordinates and type.
     *
     * @param topLeftX Top-left X coordinate
     * @param topLeftY Top-left Y coordinate
     * @param bottomRightX Bottom-right X coordinate
     * @param bottomRightY Bottom-right Y coordinate
     * @param type The type of obstacle
     */
    public Obstacle(int topLeftX, int topLeftY, int bottomRightX, int bottomRightY, ObstacleType type) {
        this.topLeftX = topLeftX;
        this.topLeftY = topLeftY;
        this.bottomRightX = bottomRightX;
        this.bottomRightY = bottomRightY;
        this.type = type;
    }

    /**
     * Constructs an obstacle centered at a position with given size and type.
     *
     * @param centerX Center X coordinate
     * @param centerY Center Y coordinate
     * @param size The size of the obstacle (assumed square)
     * @param type The type of obstacle
     */
    public Obstacle(int centerX, int centerY, int size, ObstacleType type) {
        this.topLeftX = centerX - size / 2;
        this.topLeftY = centerY - size / 2;
        this.bottomRightX = centerX + size / 2;
        this.bottomRightY = centerY + size / 2;
        this.type = type;
    }

    public Position getTopLeft() {
        return new Position(topLeftX, topLeftY);
    }

    public Position getBottomRight() {
        return new Position(bottomRightX, bottomRightY);
    }

    public ObstacleType getType() {
        return type;
    }

    public boolean blocksPosition(Position position) {
        return position.isIn(getTopLeft(), getBottomRight());
    }

    public boolean blocksPath(Position a, Position b) {
        int minX = Math.min(a.getX(), b.getX());
        int maxX = Math.max(a.getX(), b.getX());
        int minY = Math.min(a.getY(), b.getY());
        int maxY = Math.max(a.getY(), b.getY());

        return maxX >= topLeftX && minX <= bottomRightX &&
                maxY >= topLeftY && minY <= bottomRightY;
    }

    public boolean isOverlapping(Obstacle other) {
        return !(bottomRightX < other.topLeftX || topLeftX > other.bottomRightX ||
                bottomRightY < other.topLeftY || topLeftY > other.bottomRightY);
    }

    @Override
    public String toString() {
        return type + " at [" + topLeftX + "," + topLeftY + "] to [" + bottomRightX + "," + bottomRightY + "]";
    }
}