package za.co.wethinkcode.robots.infrastructure.persistence;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.NoResultException;
import jakarta.persistence.Persistence;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import kotlin.Pair;
import za.co.wethinkcode.robots.domain.maze.Maze;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.world.IWorldDataAccess;
import za.co.wethinkcode.robots.presentation.server.console.MultiServers;
import za.co.wethinkcode.robots.domain.world.World;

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
    private final EntityManagerFactory emf;// defining the creator
    private final DatabaseRobotRepository robotRepository;

    /**
     * Constructs a new WorldDatabaseManager with the specified persistence unit.
     * @param persistenceUnitName The name of the persistence unit to use
     */
    public WorldDatabaseManager(String persistenceUnitName) {
        emf = Persistence.createEntityManagerFactory(persistenceUnitName);// create a worker
        robotRepository = new DatabaseRobotRepository(this);
    }

    /**
     * Gets the EntityManagerFactory used by this manager.
     * @return The EntityManagerFactory instance
     */
    public EntityManagerFactory getEntityManagerFactory() {
        return emf;
    }

    /**
     * Checks if a world with the given name exists in the database.
     * @param worldName The name of the world to check
     * @return true if the world exists, false otherwise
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

    /**
     * Saves a world and its associated entities to the database.
     * @param world The world to save
     * @param name The name to assign to the world
     * @return JsonObject representing the saved world state
     * @throws Exception If persistence fails
     */
    @Override
    public JsonObject saveWorld(World world, String name) throws Exception {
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
            return worldToJson(world);
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw new Exception("Failed to save world", e);
        } finally {
            em.close();
        }
    }

    /**
     * Loads a world from the database by name.
     * @param name The name of the world to load
     * @return Pair containing the World entity and its JSON representation
     * @throws Exception If loading fails
     */
    @Override
    public Pair<World,JsonObject> loadWorld(String name) throws Exception {
        EntityManager em = emf.createEntityManager();
        try {
            World world = em.createQuery("SELECT w FROM World w WHERE w.name = :name", World.class)
                    .setParameter("name", name)
                    .getSingleResult();
            JsonObject worldJson=worldToJson(world);
            return new Pair<>(world,worldJson);
        } catch (NoResultException e) {
            return null;
        } catch (Exception e) {
            throw new Exception("Failed to load world", e);
        } finally {
            em.close();
        }
    }

    /**
     * Gets the JSON representation of the current active world.
     * @return JsonObject representing the current world, or null if none active
     */
    @Override
    public JsonObject getCurrentWorld() {
        World world = MultiServers.getServer().getWorld();
        if(world==null){
            return null;
        }
        return worldToJson(world);
    }

    /**
     * Gets a world by name in JSON format.
     * @param name The name of the world to retrieve
     * @return JsonObject representing the world, or null if not found
     * @throws Exception If retrieval fails
     */
    @Override
    public JsonObject getWorldByName(String name) throws Exception {
        EntityManager em = emf.createEntityManager();
        try {
            World world = em.createQuery("SELECT w FROM World w WHERE w.name = :name", World.class)
                    .setParameter("name", name)
                    .getSingleResult();
            return worldToJson(world);
        } catch (NoResultException e) {
            return null;
        } catch (Exception e) {
            throw new Exception("Failed to fetch world by name", e);
        } finally {
            em.close();
        }
    }

    /**
     * Deletes a world by name from the database.
     * @param worldName The name of the world to delete
     */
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
     * @throws UnsupportedOperationException Always throws this exception
     */
    public boolean ifNameExists(java.sql.Connection connection, String worldName) throws java.sql.SQLException {
        throw new UnsupportedOperationException("JPA version does not support direct Connection usage.");
    }

    /**
     * Provided for test compatibility. Not supported in JPA version.
     * @throws UnsupportedOperationException Always throws this exception
     */
    public World restoreWorld(java.sql.Connection conn, String name) throws java.sql.SQLException {
        throw new UnsupportedOperationException("JPA version does not support direct Connection usage.");
    }

    /**
     * Provided for test compatibility. Not supported in JPA version.
     * @throws UnsupportedOperationException Always throws this exception
     */
    public java.sql.Connection getConnection() {
        throw new UnsupportedOperationException("JPA version does not support direct Connection usage.");
    }

    /**
     * Closes the EntityManagerFactory and releases resources.
     * @throws java.sql.SQLException If closing fails
     */
    public void close() throws java.sql.SQLException {
        emf.close();
    }

    /**
     * Converts a World object into a JsonObject with all its properties.
     * @param world The World instance to convert
     * @return JsonObject representing the world
     */
    public JsonObject worldToJson(World world) {
        JsonObject worldJson = new JsonObject();

        // Basic world properties
        worldJson.addProperty("name", world.getWorldname());
        worldJson.addProperty("width", world.getWorldwidth());
        worldJson.addProperty("height", world.getWorldheight());

        // Robots
        JsonArray robotsArray = new JsonArray();
        for (Robot robot : world.getRobots()) {
            JsonObject robotJson = new JsonObject();
            robotJson.addProperty("name", robot.getName());
            robotJson.addProperty("type", robot.getType().toString());
            robotJson.addProperty("x", robot.getPosition().getX());
            robotJson.addProperty("y", robot.getPosition().getY());
            robotsArray.add(robotJson);
        }
        worldJson.add("robots", robotsArray);

        // Obstacles
        JsonArray obstaclesArray = new JsonArray();
        for (Obstacle obstacle : world.getObstacles()) {
            JsonObject obstacleJson = new JsonObject();
            obstacleJson.addProperty("type", obstacle.getType().toString());
            obstacleJson.addProperty("x", obstacle.getPosition().getX());
            obstacleJson.addProperty("y", obstacle.getPosition().getY());
            obstaclesArray.add(obstacleJson);
        }
        worldJson.add("obstacles", obstaclesArray);

        return worldJson;
    }
}