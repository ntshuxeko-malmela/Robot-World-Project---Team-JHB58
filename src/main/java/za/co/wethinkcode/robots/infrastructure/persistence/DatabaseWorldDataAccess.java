package za.co.wethinkcode.robots.infrastructure.persistence;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import za.co.wethinkcode.robots.domain.maze.Maze;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.domain.robot.IRobotRepository;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.IWorldDataAccess;
import za.co.wethinkcode.robots.domain.world.World;

/**
 * Implements IWorldDataAccess for database operations on worlds and obstacles using JPA.
 */
public class DatabaseWorldDataAccess implements IWorldDataAccess {
    private final WorldDatabaseManager worldDatabaseManager;
    private final IRobotRepository robotRepository;

    public DatabaseWorldDataAccess(WorldDatabaseManager worldDatabaseManager) {
        this.worldDatabaseManager = worldDatabaseManager;
        this.robotRepository = new DatabaseRobotRepository(worldDatabaseManager);
    }

    @Override
    public void saveWorld(World world, String worldName) throws PersistenceExceptionHandler.PersistenceException {
        EntityManager em = worldDatabaseManager.getEntityManagerFactory().createEntityManager();
        try {
            em.getTransaction().begin();
            // Check if world exists, delete if it does
            if (ifNameExists(worldName)) {
                deleteWorldByName(worldName);
            }
            world.setName(worldName);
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
            throw new PersistenceExceptionHandler.PersistenceException("Failed to save world", e);
        } finally {
            em.close();
        }
    }

    @Override
    public World loadWorld(String worldName) throws PersistenceExceptionHandler.PersistenceException {
        EntityManager em = worldDatabaseManager.getEntityManagerFactory().createEntityManager();
        try {
            World world = em.createQuery("SELECT w FROM World w WHERE w.name = :name", World.class)
                    .setParameter("name", worldName)
                    .getSingleResult();
            return world;
        } catch (NoResultException e) {
            return null;
        } catch (Exception e) {
            throw new PersistenceExceptionHandler.PersistenceException("Failed to load world", e);
        } finally {
            em.close();
        }
    }

    public boolean ifNameExists(String worldName) {
        EntityManager em = worldDatabaseManager.getEntityManagerFactory().createEntityManager();
        try {
            Long count = em.createQuery("SELECT COUNT(w) FROM World w WHERE w.name = :name", Long.class)
                    .setParameter("name", worldName)
                    .getSingleResult();
            return count > 0;
        } finally {
            em.close();
        }
    }

    public void deleteWorldByName(String worldName) {
        EntityManager em = worldDatabaseManager.getEntityManagerFactory().createEntityManager();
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
}