package za.co.wethinkcode.robots.infrastructure.persistence;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import kotlin.Pair;
import za.co.wethinkcode.robots.domain.maze.Maze;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.domain.robot.IRobotRepository;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.IWorldDataAccess;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.presentation.server.console.MultiServers;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * JPA implementation of world data access operations.
 * <p>
 * This class provides database persistence for World entities and their
 * associated robots and obstacles using Java Persistence API (JPA).
 * It implements the {@link IWorldDataAccess} interface to provide
 * standard world persistence operations.
 * </p>
 *
 * @see IWorldDataAccess
 */
public class DatabaseWorldDataAccess implements IWorldDataAccess {
    private final WorldDatabaseManager worldDatabaseManager;
    private final IRobotRepository robotRepository;

    /**
     * Constructs a new DatabaseWorldDataAccess with the specified database manager.
     * @param worldDatabaseManager The database manager to use for JPA operations
     */
    public DatabaseWorldDataAccess(WorldDatabaseManager worldDatabaseManager) {
        this.worldDatabaseManager = worldDatabaseManager;
        this.robotRepository = new DatabaseRobotRepository(worldDatabaseManager);
    }

    /**
     * Saves a world and its associated entities to the database.
     *
     * @param world The world to save
     * @param worldName The name to assign to the world
     * @return JsonObject representing the saved world state
     * @throws Exception If persistence fails
     *
     * @implNote Handles transaction management automatically
     * @implNote Deletes existing world if name already exists
     * @implNote Sets world references for all robots and obstacles
     */
    @Override
    public JsonObject saveWorld(World world, String worldName) throws Exception {
        EntityManager em = worldDatabaseManager.getEntityManagerFactory().createEntityManager();
        try {
            em.getTransaction().begin();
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
     *
     * @param worldName The name of the world to load
     * @return Pair containing the World entity and its JSON representation
     * @throws Exception If loading fails
     *
     * @implNote Returns null if world not found
     * @implNote Automatically manages EntityManager resources
     */
    @Override
    public Pair<World,JsonObject> loadWorld(String worldName) throws Exception {
        EntityManager em = worldDatabaseManager.getEntityManagerFactory().createEntityManager();
        try {
            World world = em.createQuery("SELECT w FROM World w WHERE w.name = :name", World.class)
                    .setParameter("name", worldName)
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
     *
     * @return JsonObject representing the current world, or null if none active
     */
    public JsonObject getCurrentWorld() {
        World world = MultiServers.getServer().getWorld();
        if(world==null){
            return null;
        }
        return worldToJson(world);
    }

    /**
     * Gets a world by name in JSON format.
     *
     * @param name The name of the world to retrieve
     * @return JsonObject representing the world, or null if not found
     * @throws Exception If retrieval fails
     */
    @Override
    public JsonObject getWorldByName(String name) throws Exception {
        EntityManager em = worldDatabaseManager.getEntityManagerFactory().createEntityManager();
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
     * Converts a World entity to its JSON representation.
     *
     * @param world The world to convert
     * @return JsonObject containing world data
     *
     * @implNote Includes basic properties, robots, and obstacles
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

    /**
     * Checks if a world with the given name exists.
     *
     * @param worldName The name to check
     * @return true if a world with this name exists, false otherwise
     */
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

    /**
     * Deletes a world by name.
     *
     * @param worldName The name of the world to delete
     *
     * @implNote Does nothing if world not found
     * @implNote Handles transaction management automatically
     */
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

    /**
     * Closes any resources (currently unimplemented).
     * @throws Exception If closing fails
     */
    @Override
    public void close() throws Exception {
    }
}