// domain/world/WorldDataAccess.java
package za.co.wethinkcode.robots.domain.world;

/**
 * Interface for accessing and persisting World data.
 */
public interface IWorldDataAccess {
    /**
     * Saves the world state to persistence.
     * @param world The World object to save.
     * @param name The name identifier for the world.
     * @throws Exception If persistence fails.
     */
    void saveWorld(World world, String name) throws Exception;

    /**
     * Loads a world by its name.
     * @param name The name identifier of the world to load.
     * @return The loaded World object, or null if not found.
     * @throws Exception If loading fails.
     */
    World loadWorld(String name) throws Exception;
}