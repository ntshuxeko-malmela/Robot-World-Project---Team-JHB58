package za.co.wethinkcode.robots.infrastructure.server;

import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.robot.RobotEventNotifier;
import za.co.wethinkcode.robots.domain.world.World;

import java.util.ArrayList;
import java.util.List;

/**
 * Implements RobotEventNotifier to broadcast robot events to registered listeners.
 */
public class ServerEventNotifier implements RobotEventNotifier {
    private final List<RobotEventListener> listeners = new ArrayList<>();
    private final World world;

    public ServerEventNotifier(World world) {
        this.world = world;
    }

    /**
     * Registers a listener for robot events.
     * @param listener The listener to register.
     */
    public void registerListener(RobotEventListener listener) {
        listeners.add(listener);
    }

    @Override
    public void notifyPositionChange(Robot robot, int oldX, int oldY, int newX, int newY) {
        for (RobotEventListener listener : listeners) {
            listener.onPositionChange(robot.getName(), oldX, oldY, newX, newY);
        }
    }

    @Override
    public void notifyStatusChange(Robot robot, String oldStatus, String newStatus) {
        for (RobotEventListener listener : listeners) {
            listener.onStatusChange(robot.getName(), oldStatus, newStatus);
        }
    }

    @Override
    public void notifyShieldsChange(Robot robot, int oldShields, int newShields) {
        for (RobotEventListener listener : listeners) {
            listener.onShieldsChange(robot.getName(), oldShields, newShields);
        }
    }

    @Override
    public void notifyShotsChange(Robot robot, int oldShots, int newShots) {
        for (RobotEventListener listener : listeners) {
            listener.onShotsChange(robot.getName(), oldShots, newShots);
        }
    }

    /**
     * Interface for event listeners to receive robot event notifications.
     */
    public interface RobotEventListener {
        void onPositionChange(String robotName, int oldX, int oldY, int newX, int newY);
        void onStatusChange(String robotName, String oldStatus, String newStatus);
        void onShieldsChange(String robotName, int oldShields, int newShields);
        void onShotsChange(String robotName, int oldShots, int newShots);
    }
}