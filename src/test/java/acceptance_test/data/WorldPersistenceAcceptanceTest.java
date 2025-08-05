package acceptance_test.data;

import org.junit.jupiter.api.*;
import za.co.wethinkcode.robots.*;
import za.co.wethinkcode.robots.data.WorldDatabaseManager;
import za.co.wethinkcode.robots.obstacle.*;
import za.co.wethinkcode.robots.robot.*;
import za.co.wethinkcode.robots.world.*;

import java.sql.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class WorldPersistenceAcceptanceTest {
    private WorldDatabaseManager dbManager;
    private World world;

    @BeforeAll
    void setupDatabase() throws Exception {
        dbManager = new WorldDatabaseManager("jdbc:sqlite:test_robot_world.db");
        try (Statement stmt = dbManager.connection.createStatement()) {
            stmt.execute("DROP TABLE IF EXISTS robots");
            stmt.execute("DROP TABLE IF EXISTS obstacles");
            stmt.execute("DROP TABLE IF EXISTS worlds");
            stmt.execute("CREATE TABLE worlds (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL)");
            stmt.execute("CREATE TABLE robots (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, type TEXT, x INTEGER, y INTEGER, direction TEXT, status TEXT, world_id INTEGER)");
            stmt.execute("CREATE TABLE obstacles (id INTEGER PRIMARY KEY AUTOINCREMENT, x1 INTEGER, y1 INTEGER, x2 INTEGER, y2 INTEGER, type TEXT, world_id INTEGER)");
        }
    }

    @BeforeEach
    void createWorld() {
        world = new World(false);
        Robot hal = new Robot("HAL", "soldier");
        hal.setPosition(new Position(0, 0));
        world.addRobot(hal);

        world.getObstacles().add(new Obstacle(1, 1, 1, 1, ObstacleType.MOUNTAIN));
    }

    @Test
    @DisplayName("AT-PERSIST-01: Save world with 1 robot and 1 obstacle")
    void testSaveWorld() throws Exception {
        int worldId = dbManager.saveWorld(world, "TestWorld");

        try (PreparedStatement stmt = dbManager.connection.prepareStatement("SELECT COUNT(*) FROM robots WHERE world_id = ?")) {
            stmt.setInt(1, worldId);
            ResultSet rs = stmt.executeQuery();
            assertTrue(rs.next());
            assertEquals(1, rs.getInt(1), "1 robot should be saved");
        }

        try (PreparedStatement stmt = dbManager.connection.prepareStatement("SELECT COUNT(*) FROM obstacles WHERE world_id = ?")) {
            stmt.setInt(1, worldId);
            ResultSet rs = stmt.executeQuery();
            assertTrue(rs.next());
            assertEquals(1, rs.getInt(1), "1 obstacle should be saved");
        }
    }

    @AfterAll
    void teardown() throws Exception {
        dbManager.close();
    }
}

