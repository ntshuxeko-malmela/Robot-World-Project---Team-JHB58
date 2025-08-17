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

    @Override
    public Pair<World,JsonObject> loadWorld(String worldName) throws Exception {
        EntityManager em = worldDatabaseManager.getEntityManagerFactory().createEntityManager();
//    Pair<World , JsonObject> restoreWorld(final Connection conn, String name) throws SQLException {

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

    public JsonObject getCurrentWorld() {
        // Assuming you have a way to track the current world, e.g., a field `currentWorld`
        // If not, you might want to fetch the last saved world or the first in DB
        World world = MultiServers.getServer().getWorld();
        if(world==null){
            return null;
        }
        return worldToJson(world);

    }

    @Override
    public JsonObject getWorldByName(String name) throws Exception {
        EntityManager em = worldDatabaseManager.getEntityManagerFactory().createEntityManager();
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

//    @Override
//    public boolean worldExists(String name) throws Exception {
//        return false;
//    }
//
//    @Override
//    public boolean deleteWorld(String name) throws Exception {
//        return false;
//    }

//    @Override
//    public Pair<World, JsonObject> restoreWorld(Connection conn, String name) throws SQLException {
//        return null;
//    }

    @Override
    public void close() throws Exception {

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