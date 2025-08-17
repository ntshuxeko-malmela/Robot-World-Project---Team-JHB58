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

    /**
     * Default constructor required by JPA.
     */
    public Obstacle() {}

    /**
     * Creates an obstacle with explicit boundary coordinates.
     *
     * @param topLeftX The x-coordinate of the top-left corner
     * @param topLeftY The y-coordinate of the top-left corner
     * @param bottomRightX The x-coordinate of the bottom-right corner
     * @param bottomRightY The y-coordinate of the bottom-right corner
     * @param type The type of obstacle (WALL, MOUNTAIN, etc.)
     */
    public Obstacle(int topLeftX, int topLeftY, int bottomRightX, int bottomRightY, ObstacleType type) {
        this.topLeftX = topLeftX;
        this.topLeftY = topLeftY;
        this.bottomRightX = bottomRightX;
        this.bottomRightY = bottomRightY;
        this.obstacleSize = bottomRightX - topLeftX;
        this.type = type;
        this.name = "OBSTACLE";
    }

    /**
     * Creates a square obstacle with specified center position and size.
     *
     * @param topLeftX The x-coordinate of the top-left corner
     * @param topLeftY The y-coordinate of the top-left corner
     * @param size The length of each side of the square obstacle
     * @param type The type of obstacle (WALL, MOUNTAIN, etc.)
     */
    public Obstacle(int topLeftX, int topLeftY, int size, ObstacleType type) {
        this.topLeftX = topLeftX;
        this.topLeftY = topLeftY;
        this.obstacleSize = size;
        this.bottomRightX = topLeftX + size;
        this.bottomRightY = topLeftY + size;
        this.type = type;
        this.name = type + " " + size;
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
     * Gets the center position of the obstacle.
     *
     * @return Position object representing the center point
     */
    public Position getPosition() {
        return new Position(topLeftX + obstacleSize, topLeftY + obstacleSize);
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
     * Gets the type of this obstacle.
     *
     * @return The ObstacleType enum value
     */
    public ObstacleType getType() {
        return type;
    }

    /**
     * Checks if this obstacle blocks the specified position.
     *
     * @param position The position to check
     * @return true if the position is within this obstacle's boundaries, false otherwise
     */
    public boolean blocksPosition(Position position) {
        return position.getX() >= this.topLeftX &&
                position.getX() <= this.bottomRightX &&
                position.getY() >= this.topLeftY &&
                position.getY() <= this.bottomRightY;
    }

    /**
     * Checks if this obstacle blocks the path between two positions.
     *
     * @param a The starting position
     * @param b The ending position
     * @return true if the straight line path between a and b intersects this obstacle, false otherwise
     */
    public boolean blocksPath(Position a, Position b) {
        if (a.getX() == b.getX()) { // Vertical path
            return a.getX() >= this.topLeftX &&
                    a.getX() <= this.bottomRightX &&
                    ((a.getY() >= this.topLeftY && b.getY() <= this.bottomRightY) ||
                            (b.getY() >= this.topLeftY && a.getY() <= this.bottomRightY));
        } else if (a.getY() == b.getY()) { // Horizontal path
            return a.getY() >= this.topLeftY &&
                    a.getY() <= this.bottomRightY &&
                    ((a.getX() >= this.topLeftX && b.getX() <= this.bottomRightX) ||
                            (b.getX() >= this.topLeftX && a.getX() <= this.bottomRightX));
        }
        return false;
    }

    /**
     * Checks if this obstacle overlaps with another obstacle.
     *
     * @param anotherObstacle The other obstacle to check against
     * @return true if any part of the obstacles overlap, false otherwise
     */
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

    /**
     * Returns a string representation of the obstacle.
     *
     * @return String in format "TYPE : { TopLeft-> (x,y) BottomRight-> (x,y) }"
     */
    @Override
    public String toString() {
        Position topLeft = new Position(topLeftX, topLeftY);
        Position bottomRight = new Position(bottomRightX, bottomRightY);
        return type + " : { " + "TopLeft-> " + topLeft + " BottomRight-> " + bottomRight + " } ";
    }

    // Standard getters and setters with documentation

    /**
     * Gets the name of this obstacle.
     * @return The obstacle name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the top-left x-coordinate.
     * @return x-coordinate of top-left corner
     */
    public int getTopLeftX() {
        return topLeftX;
    }

    /**
     * Gets the top-left y-coordinate.
     * @return y-coordinate of top-left corner
     */
    public int getTopLeftY() {
        return topLeftY;
    }

    /**
     * Gets the bottom-right x-coordinate.
     * @return x-coordinate of bottom-right corner
     */
    public int getBottomRightX() {
        return bottomRightX;
    }

    /**
     * Gets the bottom-right y-coordinate.
     * @return y-coordinate of bottom-right corner
     */
    public int getBottomRightY() {
        return bottomRightY;
    }

    /**
     * Sets the world this obstacle belongs to.
     * @param world The World instance
     */
    public void setWorld(World world) {
        this.world = world;
    }
}