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
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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
            if (ifNameExists(null, worldName)) {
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

    public boolean ifNameExists(Connection conn, String worldName) throws SQLException {
        return worldDatabaseManager.ifNameExists(conn, worldName);
    }

    public void deleteWorldByName(String worldName) throws SQLException {
        worldDatabaseManager.deleteWorldByName(worldName);
    }
}