package za.co.wethinkcode.robots.application.interfaces;

import java.util.List;

/**
 * Application layer abstraction for World
 * This prevents the application layer from depending directly on domain entities
 */
public interface WorldService {
    List<Object> getRobots();
    void executeCommand(String commandName, Object... args);
}
