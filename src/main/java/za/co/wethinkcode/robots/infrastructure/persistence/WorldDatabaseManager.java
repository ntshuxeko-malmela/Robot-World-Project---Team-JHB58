package za.co.wethinkcode.robots.infrastructure.persistence;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.NoResultException;
import jakarta.persistence.Persistence;
import za.co.wethinkcode.robots.domain.maze.Maze;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.IWorldDataAccess;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.presentation.server.console.MultiServers;

/**
 * Manages world persistence using JPA, implementing IWorldDataAccess.
 */
public class WorldDatabaseManager implements IWorldDataAccess {
    private final EntityManagerFactory emf;
    private final DatabaseRobotRepository robotRepository;

    public WorldDatabaseManager(String persistenceUnitName) {
        emf = Persistence.createEntityManagerFactory(persistenceUnitName);
        robotRepository = new DatabaseRobotRepository(this);
    }

    public EntityManagerFactory getEntityManagerFactory() {
        return emf;
    }

    /**
     * Checks if a world with the given name exists.
     * @param worldName The name of the world.
     * @return true if the world exists, false otherwise.
     */
    public boolean ifNameExists(String worldName) {
        EntityManager em = emf.createEntityManager();
        try {
            Long count = em.createQuery("SELECT COUNT(w) FROM World w WHERE w.name = :name", Long.class)
                    .setParameter("name", worldName)
                    .getSingleResult();
            return count > 0;
        } finally {
            em.close();
        }
    }

    @Override
    public void saveWorld(World world, String name) throws Exception {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            if (ifNameExists(name)) {
                deleteWorldByName(name);
            }
            world.setName(name);
            for (Robot robot : world.getRobots()) {
                robot.setWorld(world);
            }
            for (Obstacle obstacle : world.getObstacles()) {
                obstacle.setWorld(world);
            }
            em.persist(world);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw new Exception("Failed to save world", e);
        } finally {
            em.close();
        }
    }

    @Override
    public World loadWorld(String name) throws Exception {
        EntityManager em = emf.createEntityManager();
        try {
            World world = em.createQuery("SELECT w FROM World w WHERE w.name = :name", World.class)
                    .setParameter("name", name)
                    .getSingleResult();
            return world;
        } catch (NoResultException e) {
            return null;
        } catch (Exception e) {
            throw new Exception("Failed to load world", e);
        } finally {
            em.close();
        }
    }

    public void deleteWorldByName(String worldName) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            World world = em.createQuery("SELECT w FROM World w WHERE w.name = :name", World.class)
                    .setParameter("name", worldName)
                    .getSingleResult();
            em.remove(world);
            em.getTransaction().commit();
        } catch (NoResultException e) {
            // World not found, nothing to delete
        } finally {
            em.close();
        }
    }

    /**
     * Provided for test compatibility. Not supported in JPA version.
     */
    public boolean ifNameExists(java.sql.Connection connection, String worldName) throws java.sql.SQLException {
        throw new UnsupportedOperationException("JPA version does not support direct Connection usage.");
    }

    /**
     * Provided for test compatibility. Not supported in JPA version.
     */
    public World restoreWorld(java.sql.Connection conn, String name) throws java.sql.SQLException {
        throw new UnsupportedOperationException("JPA version does not support direct Connection usage.");
    }

    /**
     * Provided for test compatibility. Not supported in JPA version.
     */
    public java.sql.Connection getConnection() {
        throw new UnsupportedOperationException("JPA version does not support direct Connection usage.");
    }

    /**
     * Provided for test compatibility. Not supported in JPA version.
     */
    public void close() throws java.sql.SQLException {
        emf.close();
    }
}