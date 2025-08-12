package acceptance_test.InfrastructureTests.Persistence;

import org.junit.jupiter.api.*;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.robot.RobotType;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.domain.model.Direction;
import za.co.wethinkcode.robots.domain.model.OperationalStatus;
import za.co.wethinkcode.robots.infrastructure.persistence.*;
import za.co.wethinkcode.robots.infrastructure.config.Config;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PersistenceAcceptanceTests {

    private DatabaseConnectionManager testConnManager;
    private DatabaseMigrationManager migrationManager;
    private WorldRepository worldRepository;
    private DatabaseRobotRepository robotRepository;
    private static final String TEST_DB_PATH = "src/test/resources/test_robot_world.db";

    @BeforeAll
    public static void ensureTestDirectory() {
        File testDir = new File("src/test/resources");
        if (!testDir.exists()) {
            assertTrue(testDir.mkdirs(), "Failed to create src/test/resources directory");
        }
    }

    @BeforeEach
    public void setupTestDatabase() throws SQLException {
        // Delete test DB file for fresh state
        File dbFile = new File(TEST_DB_PATH);
        if (dbFile.exists()) {
            dbFile.delete();
        }

        // Override Config.DB_PATH for tests
        Config.DB_PATH = TEST_DB_PATH;

        testConnManager = new DatabaseConnectionManager();
        migrationManager = new DatabaseMigrationManager(testConnManager);
        migrationManager.migrate();

        try (Connection conn = testConnManager.getConnection();
             ResultSet rs = conn.getMetaData().getTables(null, null, "robots", null)) {
            assertTrue(rs.next(), "Robots table should exist after migration");
        }

        worldRepository = new WorldRepository(testConnManager);
        robotRepository = new DatabaseRobotRepository(testConnManager);
    }

    @AfterEach
    public void cleanupTestDatabase() throws SQLException {
        testConnManager.closeConnection();
    }

    @AfterAll
    public static void deleteTestDatabaseFile() {
        File dbFile = new File(TEST_DB_PATH);
        if (dbFile.exists()) {
            assertTrue(dbFile.delete(), "Failed to delete test database file");
        }
    }

    // Database Connection Tests
    @Test
    @DisplayName("Successful Database Connection")
    public void testSuccessfulConnection() throws SQLException {
        Connection conn = testConnManager.getConnection();
        assertNotNull(conn);
        assertFalse(conn.isClosed(), "Connection should be open");
    }

    @Test
    @DisplayName("Connection Reopens After Closure")
    public void testConnectionReopen() throws SQLException {
        Connection conn1 = testConnManager.getConnection();
        testConnManager.closeConnection();
        Connection conn2 = testConnManager.getConnection();
        assertNotNull(conn2);
        assertFalse(conn2.isClosed(), "New connection should be open");
        assertNotSame(conn1, conn2);
    }

    // Schema Migration Tests
    @Test
    @DisplayName("Schema Creation")
    public void testSchemaCreation() throws SQLException {
        try (Connection conn = testConnManager.getConnection()) {
            ResultSet rs = conn.getMetaData().getTables(null, null, "worlds", null);
            assertTrue(rs.next(), "Worlds table should exist");
            rs = conn.getMetaData().getTables(null, null, "obstacles", null);
            assertTrue(rs.next(), "Obstacles table should exist");
            rs = conn.getMetaData().getTables(null, null, "robots", null);
            assertTrue(rs.next(), "Robots table should exist");
            rs = conn.getMetaData().getIndexInfo(null, null, "worlds", false, false);
            boolean foundWorldsIndex = false;
            while (rs.next()) {
                if ("idx_worlds_name".equals(rs.getString("INDEX_NAME"))) {
                    foundWorldsIndex = true;
                }
            }
            assertTrue(foundWorldsIndex, "Worlds name index should exist");
        }
    }

    @Test
    @DisplayName("Schema Migration Idempotency")
    public void testSchemaIdempotency() throws SQLException {
        migrationManager.migrate();
        migrationManager.migrate();
        try (Connection conn = testConnManager.getConnection()) {
            ResultSet rs = conn.getMetaData().getTables(null, null, "worlds", null);
            assertTrue(rs.next(), "Worlds table should still exist");
        }
    }

    // Exception Handling Tests
    @Test
    @DisplayName("Handle SQLException")
    public void testSQLExceptionHandling() {
        assertThrows(PersistenceExceptionHandler.PersistenceException.class, () -> {
            try (Connection conn = testConnManager.getConnection()) {
                conn.createStatement().execute("INVALID QUERY");
            }
        });
    }

    // World CRUD Tests
    @Test
    @DisplayName("Create and Read World")
    public void testCreateAndReadWorld() throws Exception {
        World world = new World(false, "");
        world.setWorldheight(100);
        world.setWorldwidth(100);
        worldRepository.saveWorld(world, "TestWorld");
        World loadedWorld = worldRepository.loadWorld("TestWorld");
        assertNotNull(loadedWorld);
        assertEquals(100, loadedWorld.getWorldheight());
        assertEquals(100, loadedWorld.getWorldwidth());
    }

    @Test
    @DisplayName("Update World by Overwriting")
    public void testUpdateWorld() throws Exception {
        World initialWorld = new World(false, "");
        initialWorld.setWorldheight(50);
        initialWorld.setWorldwidth(50);
        worldRepository.saveWorld(initialWorld, "UpdateTest");
        World updatedWorld = new World(false, "");
        updatedWorld.setWorldheight(100);
        updatedWorld.setWorldwidth(100);
        worldRepository.saveWorld(updatedWorld, "UpdateTest");
        World loadedWorld = worldRepository.loadWorld("UpdateTest");
        assertNotNull(loadedWorld);
        assertEquals(100, loadedWorld.getWorldheight());
        assertEquals(100, loadedWorld.getWorldwidth());
    }

    @Test
    @DisplayName("Delete World and Verify Cascade")
    public void testDeleteWorld() throws Exception {
        World world = new World(false, "");
        world.setWorldheight(100);
        world.setWorldwidth(100);
        world.getMaze().getObstacleList().add(new Obstacle(1, 1, 2, 2, ObstacleType.MOUNTAIN));
        Robot robot = new Robot("TestBot", "hitbot", 5, 5);
        world.addRobot(robot);
        worldRepository.saveWorld(world, "DeleteTest");

        try (Connection conn = testConnManager.getConnection()) {
            conn.createStatement().execute("DELETE FROM worlds WHERE name = 'DeleteTest'");
            conn.commit();
        }

        assertNull(worldRepository.loadWorld("DeleteTest"));
        try (Connection conn = testConnManager.getConnection()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM obstacles WHERE world_id NOT IN (SELECT id FROM worlds)");
            assertTrue(rs.next() && rs.getInt(1) == 0, "Obstacles should be deleted via cascade");
            rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM robots WHERE world_id NOT IN (SELECT id FROM worlds)");
            assertTrue(rs.next() && rs.getInt(1) == 0, "Robots should be deleted via cascade");
        }
    }

    @Test
    @DisplayName("Read Non-Existent World")
    public void testReadNonExistentWorld() throws Exception {
        assertNull(worldRepository.loadWorld("NonExistent"));
    }

    @Test
    @DisplayName("Create World with Invalid Name")
    public void testCreateInvalidWorld() {
        World world = new World(false, "");
        assertThrows(PersistenceExceptionHandler.PersistenceException.class, () -> {
            worldRepository.saveWorld(world, null);
        });
    }

    // Obstacle CRUD Tests
    @Test
    @DisplayName("Create and Read Obstacles")
    public void testCreateAndReadObstacles() throws Exception {
        World world = new World(false, "");
        world.setWorldheight(100);
        world.setWorldwidth(100);
        world.getMaze().getObstacleList().add(new Obstacle(1, 1, 2, 2, ObstacleType.MOUNTAIN));
        world.getMaze().getObstacleList().add(new Obstacle(3, 3, 4, 4, ObstacleType.BOTTOMLESS_PIT));
        worldRepository.saveWorld(world, "ObstacleTest");

        World loadedWorld = worldRepository.loadWorld("ObstacleTest");
        List<Obstacle> obstacles = loadedWorld.getMaze().getObstacleList();
        assertEquals(2, obstacles.size());
        assertEquals(ObstacleType.MOUNTAIN, obstacles.get(0).getType());
        assertEquals(1, obstacles.get(0).getTopLeft().getX());
        assertEquals(ObstacleType.BOTTOMLESS_PIT, obstacles.get(1).getType());
        assertEquals(3, obstacles.get(1).getTopLeft().getX());
    }

    @Test
    @DisplayName("Update Obstacles")
    public void testUpdateObstacles() throws Exception {
        World world = new World(false, "");
        world.setWorldheight(100);
        world.setWorldwidth(100);
        world.getMaze().getObstacleList().add(new Obstacle(1, 1, 2, 2, ObstacleType.MOUNTAIN));
        worldRepository.saveWorld(world, "UpdateObstacleTest");

        world.getMaze().getObstacleList().clear();
        world.getMaze().getObstacleList().add(new Obstacle(5, 5, 6, 6, ObstacleType.LAKE));
        worldRepository.saveWorld(world, "UpdateObstacleTest");

        World loadedWorld = worldRepository.loadWorld("UpdateObstacleTest");
        List<Obstacle> obstacles = loadedWorld.getMaze().getObstacleList();
        assertEquals(1, obstacles.size());
        assertEquals(ObstacleType.LAKE, obstacles.get(0).getType());
        assertEquals(5, obstacles.get(0).getTopLeft().getX());
    }

    // Robot CRUD Tests
    @Test
    @DisplayName("Create and Read Robots with Different Types")
    public void testCreateAndReadRobots() throws Exception {
        World world = new World(false, "");
        world.setWorldheight(100);
        world.setWorldwidth(100);
        Robot robot1 = new Robot("Bot1", "sniper", 1, 5);
        robot1.setPosition(new Position(5, 5));
        robot1.setCurrentDirection(Direction.NORTH);
        robot1.setStatus(OperationalStatus.NORMAL);
        Robot robot2 = new Robot("Bot2", "soldier", 3, 3);
        robot2.setPosition(new Position(10, 10));
        robot2.setCurrentDirection(Direction.EAST);
        robot2.setStatus(OperationalStatus.NORMAL);
        Robot robot3 = new Robot("Bot3", "hitbot", 5, 5);
        robot3.setPosition(new Position(15, 15));
        robot3.setCurrentDirection(Direction.SOUTH);
        robot3.setStatus(OperationalStatus.NORMAL);
        world.addRobot(robot1);
        world.addRobot(robot2);
        world.addRobot(robot3);
        worldRepository.saveWorld(world, "RobotTest");

        World loadedWorld = worldRepository.loadWorld("RobotTest");
        List<Robot> robots = loadedWorld.getRobots();
        assertEquals(3, robots.size());

        Robot loadedSniper = robots.stream().filter(r -> r.getName().equals("Bot1")).findFirst().orElse(null);
        assertNotNull(loadedSniper);
        assertEquals(RobotType.SNIPER, loadedSniper.getType());
        assertEquals(5, loadedSniper.getPosition().getX());
        assertEquals(Direction.NORTH, loadedSniper.getCurrentDirection());
        assertEquals(OperationalStatus.NORMAL, loadedSniper.getStatus());
        assertEquals(1, loadedSniper.getShield());
        assertEquals(5, loadedSniper.getShots());

        Robot loadedSoldier = robots.stream().filter(r -> r.getName().equals("Bot2")).findFirst().orElse(null);
        assertNotNull(loadedSoldier);
        assertEquals(RobotType.SOLDIER, loadedSoldier.getType());
        assertEquals(10, loadedSoldier.getPosition().getX());
        assertEquals(Direction.EAST, loadedSoldier.getCurrentDirection());
        assertEquals(OperationalStatus.NORMAL, loadedSoldier.getStatus());
        assertEquals(3, loadedSoldier.getShield());
        assertEquals(3, loadedSoldier.getShots());

        Robot loadedHitbot = robots.stream().filter(r -> r.getName().equals("Bot3")).findFirst().orElse(null);
        assertNotNull(loadedHitbot);
        assertEquals(RobotType.HITBOT, loadedHitbot.getType());
        assertEquals(15, loadedHitbot.getPosition().getX());
        assertEquals(Direction.SOUTH, loadedHitbot.getCurrentDirection());
        assertEquals(OperationalStatus.NORMAL, loadedHitbot.getStatus());
        assertEquals(5, loadedHitbot.getShield());
        assertEquals(5, loadedHitbot.getShots());
    }

    @Test
    @DisplayName("Update Robots")
    public void testUpdateRobots() throws Exception {
        World world = new World(false, "");
        world.setWorldheight(100);
        world.setWorldwidth(100);
        Robot robot = new Robot("Bot1", "hitbot", 5, 5);
        robot.setPosition(new Position(5, 5));
        world.addRobot(robot);
        worldRepository.saveWorld(world, "UpdateRobotTest");

        robot.setPosition(new Position(10, 10));
        robot.setCurrentDirection(Direction.WEST);
        robot.setStatus(OperationalStatus.RELOAD);
        robot.decrementShot(); // Shots = 4
        robot.decrementShield(); // Shield = 4
        worldRepository.saveWorld(world, "UpdateRobotTest");

        World loadedWorld = worldRepository.loadWorld("UpdateRobotTest");
        List<Robot> robots = loadedWorld.getRobots();
        assertEquals(1, robots.size());
        Robot loadedRobot = robots.get(0);
        assertEquals(10, loadedRobot.getPosition().getX());
        assertEquals(Direction.WEST, loadedRobot.getCurrentDirection());
        assertEquals(OperationalStatus.RELOAD, loadedRobot.getStatus());
        assertEquals(4, loadedRobot.getShield());
        assertEquals(4, loadedRobot.getShots());
    }

    @Test
    @DisplayName("Create Robot with Duplicate Name")
    public void testDuplicateRobotName() throws Exception {
        World world = new World(false, "");
        world.setWorldheight(100);
        world.setWorldwidth(100);
        world.addRobot(new Robot("Bot1", "sniper", 1, 5));
        world.addRobot(new Robot("Bot1", "hitbot", 5, 5));
        assertThrows(PersistenceExceptionHandler.PersistenceException.class, () -> {
            worldRepository.saveWorld(world, "DuplicateTest");
        });
    }

    @Test
    @DisplayName("Read Robots for Non-Existent World")
    public void testReadRobotsNonExistentWorld() throws Exception {
        List<Robot> robots = robotRepository.loadRobotsForWorld(999);
        assertTrue(robots.isEmpty());
    }

    // Edge Case Tests
    @Test
    @DisplayName("Save and Load Empty World")
    public void testSaveAndLoadEmptyWorld() throws Exception {
        World emptyWorld = new World(false, "");
        emptyWorld.setWorldheight(0);
        emptyWorld.setWorldwidth(0);
        worldRepository.saveWorld(emptyWorld, "EmptyWorld");
        World loadedWorld = worldRepository.loadWorld("EmptyWorld");
        assertNotNull(loadedWorld);
        assertEquals(0, loadedWorld.getWorldheight());
        assertEquals(0, loadedWorld.getWorldwidth());
        assertTrue(loadedWorld.getMaze().getObstacleList().isEmpty());
        assertTrue(loadedWorld.getRobots().isEmpty());
    }

    @Test
    @DisplayName("Save World with Maximum Robots")
    public void testSaveMaxRobots() throws Exception {
        World world = new World(false, "");
        world.setWorldheight(10);
        world.setWorldwidth(10);
        for (int i = 0; i < 10; i++) {
            Robot robot = new Robot("Bot" + i, "hitbot", 5, 5);
            robot.setPosition(new Position(i, i));
            world.addRobot(robot);
        }
        worldRepository.saveWorld(world, "MaxRobotsTest");
        World loadedWorld = worldRepository.loadWorld("MaxRobotsTest");
        assertEquals(10, loadedWorld.getRobots().size());
    }
}