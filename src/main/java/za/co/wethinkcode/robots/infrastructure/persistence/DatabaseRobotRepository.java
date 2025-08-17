package za.co.wethinkcode.robots.infrastructure.persistence;

import jakarta.persistence.EntityManager;
import za.co.wethinkcode.robots.domain.robot.IRobotRepository;
import za.co.wethinkcode.robots.domain.robot.Robot;

import java.util.List;

/**
 * JPA-based implementation of the robot repository interface.
 * <p>
 * This class provides database persistence operations for Robot entities
 * using Java Persistence API (JPA). It implements the {@link IRobotRepository}
 * interface to provide standard repository operations.
 * </p>
 *
 * @see IRobotRepository
 */
public class DatabaseRobotRepository implements IRobotRepository {
    private final WorldDatabaseManager worldDatabaseManager;

    /**
     * Constructs a new DatabaseRobotRepository with the specified database manager.
     * @param worldDatabaseManager The database manager to use for JPA operations
     */
    public DatabaseRobotRepository(WorldDatabaseManager worldDatabaseManager) {
        this.worldDatabaseManager = worldDatabaseManager;
    }

    /**
     * Saves robots to the database (handled by cascade operations from World).
     *
     * @param robots The list of robots to save
     * @param worldId The ID of the world these robots belong to
     * @throws PersistenceExceptionHandler.PersistenceException If persistence fails
     *
     * @implNote This implementation is intentionally empty as persistence
     *           is handled by cascade operations from the World entity
     */
    @Override
    public void saveRobots(List<Robot> robots, int worldId) throws PersistenceExceptionHandler.PersistenceException {
        // Handled by World.persist() due to cascade
    }

    /**
     * Loads all robots belonging to a specific world from the database.
     *
     * @param worldId The ID of the world to load robots for
     * @return List of robots associated with the specified world
     * @throws PersistenceExceptionHandler.PersistenceException If the query fails
     *
     * @implNote Uses JPA to execute a parameterized query and returns the results
     * @implNote Automatically manages EntityManager resources
     */
    @Override
    public List<Robot> loadRobotsForWorld(int worldId) throws PersistenceExceptionHandler.PersistenceException {
        EntityManager em = worldDatabaseManager.getEntityManagerFactory().createEntityManager();
        try {
            return em.createQuery("SELECT r FROM Robot r WHERE r.world.id = :worldId", Robot.class)
                    .setParameter("worldId", worldId)
                    .getResultList();
        } catch (Exception e) {
            throw new PersistenceExceptionHandler.PersistenceException("Failed to load robots", e);
        } finally {
            em.close();
        }
    }
}