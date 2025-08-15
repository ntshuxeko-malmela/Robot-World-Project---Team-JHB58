 package za.co.wethinkcode.robots.application.Commands.robot.look;

/**
 * Application layer data class for object details
 * This removes domain dependencies by providing a simple data structure
 */
public class ObjectDetail {
    private final String type;
    private final int distance;
    private final String direction;

    public ObjectDetail(String type, int distance, String direction) {
        this.type = type;
        this.distance = distance;
        this.direction = direction;
    }

    public String getType() {
        return type;
    }

    public int getDistance() {
        return distance;
    }

    public String getDirection() {
        return direction;
    }
}
