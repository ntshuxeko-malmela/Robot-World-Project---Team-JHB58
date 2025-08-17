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
 */
public class WorldDatabaseManager implements IWorldDataAccess {
    private final EntityManagerFactory emf;// defining the creator
    private final DatabaseRobotRepository robotRepository;

    public WorldDatabaseManager(String persistenceUnitName) {
        emf = Persistence.createEntityManagerFactory(persistenceUnitName);// create a worker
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

    @Override
    public Pair<World,JsonObject> loadWorld(String name) throws Exception {
        EntityManager em = emf.createEntityManager();
//    Pair<World , JsonObject> restoreWorld(final Connection conn, String name) throws SQLException {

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

    @Override
    public JsonObject getCurrentWorld() {
        // Assuming you have a way to track the current world, e.g., a field `currentWorld`
        // If not, you might want to fetch the last saved world or the first in DB
        World world =MultiServers.getServer().getWorld();
        if(world==null){
            return null;
        }
        return worldToJson(world);

    }

    @Override
    public JsonObject getWorldByName(String name) throws Exception {
        EntityManager em = emf.createEntityManager();
        try {
            World world = em.createQuery("SELECT w FROM World w WHERE w.name = :name", World.class)
                    .setParameter("name", name)
                    .getSingleResult();
            return worldToJson(world);
        } catch (NoResultException e) {
            return null; // no world found
        } catch (Exception e) {
            throw new Exception("Failed to fetch world by name", e);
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
    /**
     * Converts a World object into a JsonObject with all its properties.
     * @param world The World instance to convert.
     * @return JsonObject representing the world.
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