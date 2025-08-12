package za.co.wethinkcode.robots.infrastructure.persistence;

import za.co.wethinkcode.robots.domain.world.IWorldDataAccess;
import za.co.wethinkcode.robots.domain.world.World;

/**
 * WorldRepository handles persistence operations for World entities.
 */
public class WorldRepository {
    private final IWorldDataAccess worldDataAccess;

    public WorldRepository(DatabaseConnectionManager connectionManager) {
        this.worldDataAccess = new DatabaseWorldDataAccess(connectionManager);
    }

    /**
     * Saves a world and its associated data to the database.
     *
     * @param world The world to save.
     * @param name  The name of the world.
     * @throws PersistenceExceptionHandler.PersistenceException If a database error occurs.
     */
    public void saveWorld(World world, String name) throws Exception {
        worldDataAccess.saveWorld(world, name);
    }

    /**
     * Loads a world from the database by name.
     *
     * @param name The name of the world to load.
     * @return The loaded World object, or null if not found.
     * @throws PersistenceExceptionHandler.PersistenceException If a database error occurs.
     */
    public World loadWorld(String name) throws Exception {
        return worldDataAccess.loadWorld(name);
    }
}