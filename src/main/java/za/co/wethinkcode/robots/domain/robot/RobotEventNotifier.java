package za.co.wethinkcode.robots.domain.robot;

import za.co.wethinkcode.robots.domain.robot.Robot;

/**
 * Interface for notifying robot events (e.g., position changes, status updates).
 */
public interface RobotEventNotifier {
    void notifyPositionChange(Robot robot, int oldX, int oldY, int newX, int newY);
    void notifyStatusChange(Robot robot, String oldStatus, String newStatus);
    void notifyShieldsChange(Robot robot, int oldShields, int newShields);
    void notifyShotsChange(Robot robot, int oldShots, int newShots);
}