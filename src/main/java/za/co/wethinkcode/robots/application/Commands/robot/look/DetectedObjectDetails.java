package za.co.wethinkcode.robots.application.Commands.robot.look;

import java.util.List;

/**
 * Application layer data class for detected object details
 * This removes domain dependencies by providing a simple data structure
 */
public class DetectedObjectDetails {
    private final List<ObjectDetail> objects;

    public DetectedObjectDetails(List<ObjectDetail> objects) {
        this.objects = objects;
    }

    public List<ObjectDetail> getObjects() {
        return objects;
    }

    public int getObjectCount() {
        return objects != null ? objects.size() : 0;
    }
}