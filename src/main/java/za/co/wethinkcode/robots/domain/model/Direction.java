package za.co.wethinkcode.robots.domain.model;

/**
 * The Direction enum represents the four cardinal directions.
 * It is used to indicate the direction in which a robot is facing or moving.
 */
public enum Direction {
    NORTH,
    SOUTH,
    WEST,
    EAST;

    public Direction turnLeft() {
        return switch (this) {
            case NORTH -> WEST;
            case WEST -> SOUTH;
            case SOUTH -> EAST;
            case EAST -> NORTH;
        };
    }

    public Direction turnRight() {
        return switch (this) {
            case NORTH -> EAST;
            case EAST -> SOUTH;
            case SOUTH -> WEST;
            case WEST -> NORTH;
        };
    }
}
