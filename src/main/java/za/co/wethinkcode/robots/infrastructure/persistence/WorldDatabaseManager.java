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

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Manages world persistence using JPA, implementing IWorldDataAccess.
 */
public class WorldDatabaseManager implements IWorldDataAccess {
    private final EntityManagerFactory emf;
    private final DatabaseRobotRepository robotRepository;
    private final Connection connection;

    public WorldDatabaseManager(String persistenceUnitName) throws SQLException {
        try {
            emf = Persistence.createEntityManagerFactory(persistenceUnitName);
        } catch (Exception e) {
            throw new SQLException("Failed to initialize JPA: " + e.getMessage(), e);
        }
        robotRepository = new DatabaseRobotRepository(this);
        this.connection = new DatabaseConnectionManager(persistenceUnitName).getConnection();
    }

    public Connection getConnection() throws SQLException {
        return connection;
    }

    public EntityManagerFactory getEntityManagerFactory() {
        return emf;
    }

    /**
     * Checks if a world with the given name exists.
     * @param conn The database connection (for compatibility).
     * @param worldName The name of the world.
     * @return true if the world exists, false otherwise.
     * @throws SQLException If a database error occurs.
     */
    public boolean ifNameExists(Connection conn, String worldName) throws SQLException {
        EntityManager em = emf.createEntityManager();
        try {
            Long count = em.createQuery("SELECT COUNT(w) FROM World w WHERE w.name = :name", Long.class)
                    .setParameter("name", worldName)
                    .getSingleResult();
            return count > 0;
        } catch (Exception e) {
            throw new SQLException("Error checking world existence: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    /**
     * Deletes a world by name, cascading to robots and obstacles.
     * @param worldName The name of the world to delete.
     * @throws SQLException If a database error occurs.
     */
    public void deleteWorldByName(String worldName) throws SQLException {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            World world = em.createQuery("SELECT w FROM World w WHERE w.name = :name", World.class)
                    .setParameter("name", worldName)
                    .getSingleResult();
            if (world != null) {
                em.remove(world);
            }
            em.getTransaction().commit();
        } catch (NoResultException e) {
            // World not found, no action needed
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw new SQLException("Error deleting world: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public void saveWorld(World world, String name) throws PersistenceExceptionHandler.PersistenceException {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            World existingWorld = null;
            try {
                existingWorld = em.createQuery("SELECT w FROM World w WHERE w.name = :name", World.class)
                        .setParameter("name", name)
                        .getSingleResult();
            } catch (NoResultException e) {
                // No existing world, proceed with save
            }
            if (existingWorld != null) {
                em.remove(existingWorld);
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
            throw new PersistenceExceptionHandler.PersistenceException("Failed to save world", e);
        } finally {
            em.close();
        }
    }

    @Override
    public World loadWorld(String name) throws PersistenceExceptionHandler.PersistenceException {
        EntityManager em = emf.createEntityManager();
        try {
            World world = em.createQuery("SELECT w FROM World w WHERE w.name = :name", World.class)
                    .setParameter("name", name)
                    .getSingleResult();
            if (world == null) {
                return null;
            }
            StringBuilder mazeConfig = new StringBuilder();
            for (Obstacle o : world.getObstacles()) {
                String typeCode = switch (o.getType()) {
                    case BOTTOMLESS_PIT -> "BP";
                    case MOUNTAIN -> "M";
                    case LAKE -> "L";
                };
                mazeConfig.append(String.format("%s-%d,%d:%d,%d ",
                        typeCode,
                        o.getTopLeft().getX(), o.getTopLeft().getY(),
                        o.getBottomRight().getX(), o.getBottomRight().getY()));
            }
            world.setMaze(new Maze(mazeConfig.toString().trim()));
            world.setEnableGUI(!java.awt.GraphicsEnvironment.isHeadless());
            return world;
        } catch (NoResultException e) {
            return null;
        } catch (Exception e) {
            throw new PersistenceExceptionHandler.PersistenceException("Failed to load world: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    public World restoreWorld(Connection conn, String name) throws PersistenceExceptionHandler.PersistenceException {
        World world = loadWorld(name);
        if (world != null) {
            MultiServers.setWorldInstance(world);
            System.out.println("The new world size is: " + world.getWorldheight() + "," + world.getWorldwidth());
        } else {
            System.out.println("World not found.");
        }
        return world;
    }

    public void close() throws SQLException {
        emf.close();
        connection.close();
    }
}