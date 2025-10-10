package za.co.wethinkcode.robots.domain.world;

import com.google.gson.JsonObject;
import kotlin.Pair;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Interface for world persistence operations
 */
public interface IWorldDataAccess {
    /**
     * Saves a world state with the given name
     * @param world The world to persist
     * @param name Identifier for the world
     * @return JSON representation of the saved world
     * @throws Exception if persistence fails
     */
    JsonObject saveWorld(World world, String name) throws Exception;

    /**
     * Restores a world by name
     *
     * @param name The world identifier
     * @return Pair containing the World object and its JSON representation,
     * or null if not found
     * @throws Exception if restoration fails
     */
    Pair<World, JsonObject> loadWorld(String name) throws Exception;

    public boolean worldExists(String name) throws Exception;

    public boolean deleteWorld(String name) throws Exception;

    /**
     * Gets JSON representation of the currently active world
     * @return World state as JSON
     */
    JsonObject getCurrentWorld();

    /**
     * Gets JSON representation of a named world
     * @param name World identifier
     * @return World state as JSON or null if not found
     * @throws Exception if database access fails
     */
    JsonObject getWorldByName(String name) throws Exception;

    /**
     * Checks if a world exists
     * @param name World identifier to check
     * @return true if world exists in persistence
     * @throws Exception if database access fails
     */
//    boolean worldExists(String name) throws Exception;

    /**
     * Deletes a world by name
     * @param name World identifier to delete
     * @return true if deletion succeeded, false otherwise
     * @throws Exception if deletion fails
     */
//    boolean deleteWorld(String name) throws Exception;

//    Pair<World , JsonObject> restoreWorld(Connection conn, String name) throws SQLException;

    /**
     * Closes persistence resources
     * @throws Exception if closing fails
     */
    void close() throws Exception;
}