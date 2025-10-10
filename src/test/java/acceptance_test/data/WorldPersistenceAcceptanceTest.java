package acceptance_test.data;

import org.junit.jupiter.api.*;
import za.co.wethinkcode.robots.domain.model.OperationalStatus;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.infrastructure.persistence.WorldDatabaseManager;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.domain.model.Direction;
import com.google.gson.JsonObject;

import java.sql.*;

import static org.junit.jupiter.api.Assertions.*;

public class WorldPersistenceAcceptanceTest {
    private WorldDatabaseManager dbManager;
    private final String DB_FILE = "robotWorldsPU";
    private World world;

    @BeforeEach
    void setUp() throws Exception {
        dbManager = new WorldDatabaseManager(DB_FILE);
        // Ensure a clean slate for each test
        dbManager.getConnection().createStatement().executeUpdate("DELETE FROM robots");
        dbManager.getConnection().createStatement().executeUpdate("DELETE FROM obstacles");
        dbManager.getConnection().createStatement().executeUpdate("DELETE FROM worlds");
    }

    @Test
    @DisplayName("AT-DB-01: Save empty world")
    void testSaveEmptyWorld() throws Exception {
        world = new World(false, "none"); // Use the new constructor
        JsonObject result = dbManager.saveWorld(world, "EmptyWorld");
        int worldId = result.get("id").getAsInt();

        try (ResultSet robotRs = dbManager.getConnection().prepareStatement("SELECT COUNT(*) FROM robots WHERE world_id = " + worldId).executeQuery();
             ResultSet obsRs = dbManager.getConnection().prepareStatement("SELECT COUNT(*) FROM obstacles WHERE world_id = " + worldId).executeQuery()) {
            assertTrue(robotRs.next());
            assertEquals(0, robotRs.getInt(1), "No robots should be saved");

            assertTrue(obsRs.next());
            assertEquals(0, obsRs.getInt(1), "No obstacles should be saved");
        }
    }

    @Test
    @DisplayName("AT-DB-02: Save 1 robot and 1 obstacle")
    void testSaveOneRobotOneObstacle() throws Exception {
        world = new World(false, "none");

        Robot r1 = new Robot("HAL", Direction.NORTH);
        r1.setPosition(new Position(0, 0));
        world.addRobot(r1);

        world.getObstacles().add(new Obstacle(1, 1, 1, 1, ObstacleType.MOUNTAIN));
        JsonObject result = dbManager.saveWorld(world, "TestWorld");
        int worldId = result.get("id").getAsInt();

        try (ResultSet robotRs = dbManager.getConnection().prepareStatement("SELECT COUNT(*) FROM robots WHERE world_id = " + worldId).executeQuery();
             ResultSet obsRs = dbManager.getConnection().prepareStatement("SELECT COUNT(*) FROM obstacles WHERE world_id = " + worldId).executeQuery()) {
            assertTrue(robotRs.next());
            assertEquals(1, robotRs.getInt(1), "One robot should be saved");

            assertTrue(obsRs.next());
            assertEquals(1, obsRs.getInt(1), "One obstacle should be saved");
        }
    }

    @Test
    @DisplayName("AT-DB-03: Save and load world state")
    void testSaveAndLoadWorld() throws Exception {
        world = new World(false, "none");

        Robot r1 = new Robot("HAL", Direction.NORTH);
        r1.setPosition(new Position(2, 2));
        world.addRobot(r1);

        world.getObstacles().add(new Obstacle(5, 5, 4, 4, ObstacleType.LAKE));
        JsonObject result = dbManager.saveWorld(world, "LoadedWorld");
        int worldId = result.get("id").getAsInt();

        try (ResultSet robotRs = dbManager.getConnection().prepareStatement("SELECT * FROM robots WHERE world_id = " + worldId).executeQuery();
             ResultSet obsRs = dbManager.getConnection().prepareStatement("SELECT * FROM obstacles WHERE world_id = " + worldId).executeQuery()) {
            assertTrue(robotRs.next());
            assertEquals("HAL", robotRs.getString("name"));
            assertEquals(2, robotRs.getInt("x"));
            assertEquals(2, robotRs.getInt("y"));
            assertEquals("NORTH", robotRs.getString("direction"));

            assertTrue(obsRs.next());
            assertEquals("LAKE", obsRs.getString("type"));
        }
    }

    @Test
    @DisplayName("AT-DB-04: Save DEAD robot")
    void testSaveDeadRobot() throws Exception {
        world = new World(false, "none");

        Robot r1 = new Robot("RIPBOT", Direction.NORTH);
        r1.setPosition(new Position(5, 5));
        r1.setStatus(OperationalStatus.DEAD);
        world.addRobot(r1);

        JsonObject result = dbManager.saveWorld(world, "DeadWorld");
        int worldId = result.get("id").getAsInt();

        try (ResultSet robotRs = dbManager.getConnection().prepareStatement("SELECT status FROM robots WHERE world_id = " + worldId).executeQuery()) {
            assertTrue(robotRs.next());
            assertEquals("DEAD", robotRs.getString("status"));
        }
    }

    @Test
    @DisplayName("AT-DB-05: Duplicate robot name should not be allowed")
    void testDuplicateRobotNameFails() throws Exception {
        world = new World(false, "none");

        Robot r1 = new Robot("X", Direction.NORTH);
        r1.setPosition(new Position(0, 0));
        world.addRobot(r1);

        dbManager.saveWorld(world, "First");

        Robot r2 = new Robot("X", Direction.NORTH);
        r2.setPosition(new Position(1, 1));
        world.addRobot(r2);

        assertThrows(SQLException.class, () -> dbManager.saveWorld(world, "Second"),
                "Should throw exception due to duplicate robot name");
    }

    @Test
    @DisplayName("AT-DB-06: Save multiple robots and obstacles")
    void testSaveMultipleRobotsAndObstacles() throws Exception {
        world = new World(false, "none");

        for (int i = 0; i < 3; i++) {
            Robot r = new Robot("Bot" + i, Direction.NORTH);
            r.setPosition(new Position(i, i));
            world.addRobot(r);
        }

        world.getObstacles().add(new Obstacle(0, 1, 0, 1, ObstacleType.MOUNTAIN));
        world.getObstacles().add(new Obstacle(2, 2, 2, 2, ObstacleType.LAKE));

        JsonObject result = dbManager.saveWorld(world, "BulkWorld");
        int worldId = result.get("id").getAsInt();

        try (ResultSet robotRs = dbManager.getConnection().prepareStatement("SELECT COUNT(*) FROM robots WHERE world_id = " + worldId).executeQuery();
             ResultSet obsRs = dbManager.getConnection().prepareStatement("SELECT COUNT(*) FROM obstacles WHERE world_id = " + worldId).executeQuery()) {
            assertTrue(robotRs.next());
            assertEquals(3, robotRs.getInt(1), "Three robots should be saved");

            assertTrue(obsRs.next());
            assertEquals(2, obsRs.getInt(1), "Two obstacles should be saved");
        }
    }

    @Test
    @DisplayName("AT-DB-07: Load saved world with correct data")
    void testLoadSavedWorld() throws Exception {
        world = new World(false, "none");

        Robot hal = new Robot("HAL", Direction.NORTH);
        hal.setPosition(new Position(0, 0));
        hal.setType("soldier"); // Set type to match test expectation
        world.addRobot(hal);

        world.getObstacles().add(new Obstacle(1, 1, 1, 1, ObstacleType.MOUNTAIN));

        JsonObject result = dbManager.saveWorld(world, "RestorationTestWorld");
        int worldId = result.get("id").getAsInt();

        try (ResultSet worldRs = dbManager.getConnection().prepareStatement("SELECT name FROM worlds WHERE id = " + worldId).executeQuery();
             ResultSet robotRs = dbManager.getConnection().prepareStatement("SELECT * FROM robots WHERE world_id = " + worldId).executeQuery();
             ResultSet obsRs = dbManager.getConnection().prepareStatement("SELECT * FROM obstacles WHERE world_id = " + worldId).executeQuery()) {
            assertTrue(worldRs.next());
            assertEquals("RestorationTestWorld", worldRs.getString("name"));

            assertTrue(robotRs.next());
            assertEquals("HAL", robotRs.getString("name"));
            assertEquals("soldier", robotRs.getString("type")); // Now matches schema

            assertTrue(obsRs.next());
            assertEquals("MOUNTAIN", obsRs.getString("type"));
        }
    }

    @AfterEach
    void tearDown() throws Exception {
        if (dbManager != null) {
            try (Connection conn = dbManager.getConnection()) {
                conn.createStatement().executeUpdate("DELETE FROM robots");
                conn.createStatement().executeUpdate("DELETE FROM obstacles");
                conn.createStatement().executeUpdate("DELETE FROM worlds");
            }
            dbManager.close();
        }
    }
}