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

    @Column(name = "name")
    private String name;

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
        this.name = "OBSTACLE"; // Default name as in original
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
        this.name = type + " " + size; // Match original naming convention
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
        return new Position(topLeftX + (bottomRightX - topLeftX) / 2, topLeftY + (bottomRightY - topLeftY) / 2);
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
        return position.isIn(getTopLeft(), getBottomRight());
    }

    /**
     * Checks if this obstacle blocks the path between two positions.
     *
     * @param a The starting position
     * @param b The ending position
     * @return true if the straight line path between a and b intersects this obstacle, false otherwise
     */
    public boolean blocksPath(Position a, Position b) {
        int minX = Math.min(a.getX(), b.getX());
        int maxX = Math.max(a.getX(), b.getX());
        int minY = Math.min(a.getY(), b.getY());
        int maxY = Math.max(a.getY(), b.getY());

        return maxX >= topLeftX && minX <= bottomRightX &&
                maxY >= topLeftY && minY <= bottomRightY;
    }

    /**
     * Checks if this obstacle overlaps with another obstacle.
     *
     * @param anotherObstacle The other obstacle to check against
     * @return true if any part of the obstacles overlap, false otherwise
     */
    public boolean isOverlapping(Obstacle anotherObstacle) {
        return !(bottomRightX < anotherObstacle.topLeftX || topLeftX > anotherObstacle.bottomRightX ||
                bottomRightY < anotherObstacle.topLeftY || topLeftY > anotherObstacle.bottomRightY);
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
        return type + " : { TopLeft-> " + topLeft + " BottomRight-> " + bottomRight + " }";
    }

    // Standard getters and setters with documentation

    /**
     * Gets the name of this obstacle.
     *
     * @return The obstacle name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the top-left x-coordinate.
     *
     * @return x-coordinate of top-left corner
     */
    public int getTopLeftX() {
        return topLeftX;
    }

    /**
     * Gets the top-left y-coordinate.
     *
     * @return y-coordinate of top-left corner
     */
    public int getTopLeftY() {
        return topLeftY;
    }

    /**
     * Gets the bottom-right x-coordinate.
     *
     * @return x-coordinate of bottom-right corner
     */
    public int getBottomRightX() {
        return bottomRightX;
    }

    /**
     * Gets the bottom-right y-coordinate.
     *
     * @return y-coordinate of bottom-right corner
     */
    public int getBottomRightY() {
        return bottomRightY;
    }

    /**
     * Sets the world this obstacle belongs to.
     *
     * @param world The World instance
     */
    public void setWorld(World world) {
        this.world = world;
    }

    /**
     * Gets the database ID.
     *
     * @return The ID
     */
    public Integer getId() {
        return id;
    }

    /**
     * Sets the database ID.
     *
     * @param id The ID to set
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * Sets the top-left x-coordinate.
     *
     * @param topLeftX The x-coordinate to set
     */
    public void setTopLeftX(int topLeftX) {
        this.topLeftX = topLeftX;
    }

    /**
     * Sets the top-left y-coordinate.
     *
     * @param topLeftY The y-coordinate to set
     */
    public void setTopLeftY(int topLeftY) {
        this.topLeftY = topLeftY;
    }

    /**
     * Sets the bottom-right x-coordinate.
     *
     * @param bottomRightX The x-coordinate to set
     */
    public void setBottomRightX(int bottomRightX) {
        this.bottomRightX = bottomRightX;
    }

    /**
     * Sets the bottom-right y-coordinate.
     *
     * @param bottomRightY The y-coordinate to set
     */
    public void setBottomRightY(int bottomRightY) {
        this.bottomRightY = bottomRightY;
    }

    /**
     * Sets the type of this obstacle.
     *
     * @param type The ObstacleType to set
     */
    public void setType(ObstacleType type) {
        this.type = type;
    }

    /**
     * Sets the name of this obstacle.
     *
     * @param name The name to set
     */
    public void setName(String name) {
        this.name = name;
    }
}