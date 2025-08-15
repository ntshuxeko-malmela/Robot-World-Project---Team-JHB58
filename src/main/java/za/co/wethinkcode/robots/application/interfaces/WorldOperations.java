package za.co.wethinkcode.robots.application.interfaces;

import com.google.gson.JsonObject;

/**
 * Application layer interface for world operations
 * This prevents commands from depending directly on domain objects
 */
public interface WorldOperations {
    JsonObject executeRobotCommand(String robotName, String command, Object... args);
    JsonObject getRobotState(String robotName);
    JsonObject getAllRobots();
    JsonObject getWorldStatus();
    boolean isRobotExists(String robotName);
    JsonObject addRobot(String robotType, String robotName);
}
