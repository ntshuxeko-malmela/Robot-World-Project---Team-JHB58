package za.co.wethinkcode.robots.infrastructure.persistence;

import jakarta.persistence.EntityManager;
import za.co.wethinkcode.robots.domain.robot.IRobotRepository;
import za.co.wethinkcode.robots.domain.robot.Robot;

import java.util.List;

/**
 * Implements IRobotRepository using JPA.
 */
public class DatabaseRobotRepository implements IRobotRepository {
    private final WorldDatabaseManager worldDatabaseManager;

    public DatabaseRobotRepository(WorldDatabaseManager worldDatabaseManager) {
        this.worldDatabaseManager = worldDatabaseManager;
    }

    @Override
    public void saveRobots(List<Robot> robots, int worldId) throws PersistenceExceptionHandler.PersistenceException {
        // Handled by World.persist() due to cascade
    }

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