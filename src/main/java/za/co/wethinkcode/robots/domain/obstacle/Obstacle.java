package za.co.wethinkcode.robots.domain.obstacle;

import jakarta.persistence.*;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.domain.world.World;

/**
 * Represents an obstacle in the game world that can block robot movement or line of sight.
 * This entity is persisted in the database and can be of different types (e.g., WALL, MOUNTAIN, LAKE).
 *
 * <p>Obstacles are rectangular in shape and defined by their top-left and bottom-right coordinates.
 * They can be created with either explicit coordinates or a top-left position and size.</p>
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
    @Column(name = "type")
    private ObstacleType type;

    @Column(name = "name")
    private String name;

    @ManyToOne
    @JoinColumn(name = "world_id")
    private World world;

    private final int obstacleSize;

    /**
     * Default constructor for JPA.
     */
    public Obstacle() {
        this.obstacleSize = 0;
    }

    /**
     * Constructor to create an obstacle with explicit coordinates.
     *
     * @param topLeftX     the x-coordinate of the top-left corner
     * @param topLeftY     the y-coordinate of the top-left corner
     * @param bottomRightX the x-coordinate of the bottom-right corner
     * @param bottomRightY the y-coordinate of the bottom-right corner
     * @param type         the type of obstacle
     */
    public Obstacle(int topLeftX, int topLeftY, int bottomRightX, int bottomRightY, ObstacleType type) {
        this.topLeftX = topLeftX;
        this.topLeftY = topLeftY;
        this.bottomRightX = bottomRightX;
        this.bottomRightY = bottomRightY;
        this.type = type;
        this.obstacleSize = bottomRightX - topLeftX;
        this.name = "OBSTACLE";
    }

    /**
     * Constructor to create an obstacle with a top-left position and size.
     *
     * @param topLeftX the x-coordinate of the top-left corner
     * @param topLeftY the y-coordinate of the top-left corner
     * @param size     the size of the obstacle (assumed square)
     * @param type     the type of obstacle
     */
    public Obstacle(int topLeftX, int topLeftY, int size, ObstacleType type) {
        this.topLeftX = topLeftX;
        this.topLeftY = topLeftY;
        this.bottomRightX = topLeftX + size;
        this.bottomRightY = topLeftY + size;
        this.type = type;
        this.obstacleSize = size;
        this.name = type + " " + size;
    }

    /**
     * Gets the top-left position of the obstacle.
     *
     * @return Position object representing the top-left corner
     */
    public Position getTopLeft() {
        return new Position(topLeftX, topLeftY);
    }

    /**
     * Gets the bottom-right position of the obstacle.
     *
     * @return Position object representing the bottom-right corner
     */
    public Position getBottomRight() {
        return new Position(bottomRightX, bottomRightY);
    }

    /**
     * Gets the center position of the obstacle (for some calculations).
     *
     * @return Position object representing the center point
     */
    public Position getPosition() {
        return new Position(topLeftX + obstacleSize, topLeftY + obstacleSize);
    }

    /**
     * Gets the type of this obstacle.
     *
     * @return The ObstacleType enum value
     */
    public ObstacleType getType() {
        return type;
    }

    /**
     * Gets the name of this obstacle.
     *
     * @return the name of the obstacle
     */
    public String getName() {
        return name;
    }

    /**
     * Checks if this obstacle blocks access to the specified position.
     *
     * @param position the position to check
     * @return true if the position falls within the obstacle's area
     */
    public boolean blocksPosition(Position position) {
        return position.getX() >= this.topLeftX && position.getX() <= this.bottomRightX &&
                position.getY() >= this.topLeftY && position.getY() <= this.bottomRightY;
    }

    /**
     * Checks if this obstacle blocks the path between two positions.
     * Only supports straight lines (horizontal or vertical).
     *
     * @param a the starting position
     * @param b the ending position
     * @return true if this obstacle is in the path
     */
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

    /**
     * Checks if this obstacle overlaps with another obstacle.
     *
     * @param anotherObstacle the other obstacle to check
     * @return true if any part of the obstacles overlap
     */
    public boolean isOverlapping(Obstacle anotherObstacle) {
        for (int x = anotherObstacle.getTopLeft().getX(); x < anotherObstacle.getBottomRight().getX(); x++) {
            for (int y = anotherObstacle.getTopLeft().getY(); y < anotherObstacle.getBottomRight().getY(); y++) {
                if (blocksPosition(new Position(x, y))) return true;
            }
        }
        return false;
    }

    /**
     * Returns a string representation of the obstacle.
     *
     * @return String representation including type and corners
     */
    @Override
    public String toString() {
        return type + " : { TopLeft-> " + getTopLeft() + " BottomRight-> " + getBottomRight() + " }";
    }

    // JPA standard getters and setters

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setWorld(World world) {
        this.world = world;
    }

    public World getWorld() {
        return world;
    }
}