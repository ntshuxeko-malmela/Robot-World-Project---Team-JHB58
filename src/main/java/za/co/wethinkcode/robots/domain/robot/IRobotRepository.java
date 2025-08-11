package za.co.wethinkcode.robots.domain.robot;

import java.util.List;

/**
 * Interface for accessing and persisting Robot data.
 */
public interface IRobotRepository {
    /**
     * Saves a list of robots associated with a world.
     * @param robots The list of Robot objects to save.
     * @param worldId The ID of the associated world.
     * @throws Exception If persistence fails.
     */
    void saveRobots(List<Robot> robots, int worldId) throws Exception;

    /**
     * Loads robots for a specific world.
     * @param worldId The ID of the world to load robots for.
     * @return A list of loaded Robot objects.
     * @throws Exception If loading fails.
     */
    List<Robot> loadRobotsForWorld(int worldId) throws Exception;
}