package za.co.wethinkcode.robots.infrastructure.persistence;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.NoResultException;
import jakarta.persistence.Persistence;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import kotlin.Pair;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.world.IWorldDataAccess;
import za.co.wethinkcode.robots.domain.world.World;

import java.util.List;

/**
 * Manages world persistence using JPA, implementing IWorldDataAccess.
 * <p>
 * This class provides database operations for World entities and their associated
 * robots and obstacles using Java Persistence API (JPA). It handles:
 * <ul>
 *   <li>World creation, loading and deletion</li>
 *   <li>Entity relationship management</li>
 *   <li>Transaction handling</li>
 *   <li>JSON serialization of world state</li>
 * </ul>
 * </p>
 *
 * @see IWorldDataAccess
 */
public class WorldDatabaseManager implements IWorldDataAccess {
    private final EntityManagerFactory entityManagerFactory;

    public WorldDatabaseManager(String persistenceUnitName) {
        this.entityManagerFactory = Persistence.createEntityManagerFactory(persistenceUnitName);
    }

    /**
     * Saves a world state with the given name.
     *
     * @param world The world to persist
     * @param name Identifier for the world
     * @return JSON representation of the saved world
     * @throws Exception if persistence fails
     */
    @Override
    public JsonObject saveWorld(World world, String name) throws Exception {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            em.getTransaction().begin();
            world.setName(name); // Set the name before persisting
            // Ensure all robots have their associatedWorld set to this world
            for (Robot robot : world.getRobots()) {
                if (robot.getWorld() == null) {
                    robot.setWorld(world);
                }
            }
            em.merge(world); // Merge to handle existing or new entities
            em.getTransaction().commit();
            return createWorldJson(world);
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new PersistenceExceptionHandler.PersistenceException("Failed to save world", e);
        } finally {
            em.close();
        }
    }

    /**
     * Restores a world by name.
     *
     * @param name The world identifier
     * @return Pair containing the World object and its JSON representation,
     * or null if not found
     * @throws Exception if restoration fails
     */
    @Override
    public Pair<World, JsonObject> loadWorld(String name) throws Exception {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            World world = em.createQuery("SELECT w FROM World w WHERE w.name = :name", World.class)
                    .setParameter("name", name)
                    .getSingleResult();
            JsonObject worldJson = createWorldJson(world);
            return new Pair<>(world, worldJson);
        } catch (NoResultException e) {
            return null;
        } catch (Exception e) {
            throw new PersistenceExceptionHandler.PersistenceException("Failed to load world", e);
        } finally {
            em.close();
        }
    }

    /**
     * Gets JSON representation of the currently active world.
     *
     * @return World state as JSON
     */
    @Override
    public JsonObject getCurrentWorld() {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            World currentWorld = em.createQuery("SELECT w FROM World w ORDER BY w.id DESC", World.class)
                    .setMaxResults(1)
                    .getSingleResult();
            return createWorldJson(currentWorld);
        } catch (NoResultException e) {
            return null;
        } catch (Exception e) {
            throw new PersistenceExceptionHandler.PersistenceException("Failed to get current world", e);
        } finally {
            em.close();
        }
    }

    /**
     * Gets JSON representation of a named world.
     *
     * @param name World identifier
     * @return World state as JSON or null if not found
     * @throws Exception if database access fails
     */
    @Override
    public JsonObject getWorldByName(String name) throws Exception {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            World world = em.createQuery("SELECT w FROM World w WHERE w.name = :name", World.class)
                    .setParameter("name", name)
                    .getSingleResult();
            return createWorldJson(world);
        } catch (NoResultException e) {
            return null;
        } catch (Exception e) {
            throw new PersistenceExceptionHandler.PersistenceException("Failed to get world by name", e);
        } finally {
            em.close();
        }
    }

    /**
     * Checks if a world exists.
     *
     * @param name World identifier to check
     * @return true if world exists in persistence
     * @throws Exception if database access fails
     */
    @Override
    public boolean worldExists(String name) throws Exception {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            long count = em.createQuery("SELECT COUNT(w) FROM World w WHERE w.name = :name", Long.class)
                    .setParameter("name", name)
                    .getSingleResult();
            return count > 0;
        } catch (Exception e) {
            throw new PersistenceExceptionHandler.PersistenceException("Failed to check world existence", e);
        } finally {
            em.close();
        }
    }

    /**
     * Deletes a world by name.
     *
     * @param name World identifier to delete
     * @return true if deletion succeeded, false otherwise
     * @throws Exception if deletion fails
     */
    @Override
    public boolean deleteWorld(String name) throws Exception {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            em.getTransaction().begin();
            World world = em.createQuery("SELECT w FROM World w WHERE w.name = :name", World.class)
                    .setParameter("name", name)
                    .getSingleResult();
            em.remove(world);
            em.getTransaction().commit();
            return true;
        } catch (NoResultException e) {
            return false;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new PersistenceExceptionHandler.PersistenceException("Failed to delete world", e);
        } finally {
            em.close();
        }
    }

    /**
     * Closes persistence resources.
     *
     * @throws Exception if closing fails
     */
    @Override
    public void close() throws Exception {
        if (entityManagerFactory != null && entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
        }
    }

    /**
     * Gets a new EntityManager instance for database operations.
     *
     * @return A new EntityManager
     */
    public EntityManager getEntityManager() {
        return entityManagerFactory.createEntityManager();
    }

    /**
     * Creates a JSON representation of a World object.
     *
     * @param world The world to serialize
     * @return JsonObject containing the world's data
     */
    private JsonObject createWorldJson(World world) {
        JsonObject worldJson = new JsonObject();
        worldJson.addProperty("name", world.getName());

        // Calculate width and height based on the BOTTOM_RIGHT position
        int width = world.getBOTTOM_RIGHT().getX() + 1;
        int height = world.getBOTTOM_RIGHT().getY() + 1;
        worldJson.addProperty("width", width);
        worldJson.addProperty("height", height);

        // Get obstacles using the updated getter
        worldJson.add("obstacles", createObstaclesJson(world.getObstacles()));

        // Get robots using the existing getter
        worldJson.add("robots", createRobotsJson(world.getRobots()));

        return worldJson;
    }

    /**
     * Creates a JSON array of obstacles.
     *
     * @param obstacles List of obstacles to serialize
     * @return JsonArray of obstacle data
     */
    private JsonArray createObstaclesJson(List<Obstacle> obstacles) {
        JsonArray obstaclesJson = new JsonArray();
        for (Obstacle obstacle : obstacles) {
            JsonObject objJson = new JsonObject();
            objJson.addProperty("type", obstacle.getType().toString());
            objJson.addProperty("topLeftX", obstacle.getTopLeft().getX());
            objJson.addProperty("topLeftY", obstacle.getTopLeft().getY());
            objJson.addProperty("bottomRightX", obstacle.getBottomRight().getX());
            objJson.addProperty("bottomRightY", obstacle.getBottomRight().getY());
            obstaclesJson.add(objJson);
        }
        return obstaclesJson;
    }

    /**
     * Creates a JSON array of robots.
     *
     * @param robots List of robots to serialize
     * @return JsonArray of robot data
     */
    private JsonArray createRobotsJson(List<Robot> robots) {
        JsonArray robotsJson = new JsonArray();
        for (Robot robot : robots) {
            JsonObject robotJson = new JsonObject();
            robotJson.addProperty("name", robot.getName());
            robotJson.addProperty("type", robot.getType().toString());
            robotJson.addProperty("positionX", robot.getPosition().getX());
            robotJson.addProperty("positionY", robot.getPosition().getY());
            robotJson.addProperty("direction", robot.getCurrentDirection().toString());
            robotJson.addProperty("shields", robot.getShield());
            robotJson.addProperty("shots", robot.getShots());
            robotJson.addProperty("status", robot.getStatus().toString());
            robotsJson.add(robotJson);
        }
        return robotsJson;
    }
}