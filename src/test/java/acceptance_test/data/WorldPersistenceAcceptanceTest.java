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
import kotlin.Pair;

import jakarta.persistence.EntityManager;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Acceptance tests for verifying the persistence functionality of the World, Robot, and Obstacle entities
 * using the WorldDatabaseManager with the test-specific persistence unit 'robotWorldsTestPU'.
 */
public class WorldPersistenceAcceptanceTest {
    private WorldDatabaseManager dbManager;
    private final String TEST_DB_FILE = "robotWorldsTestPU"; // Test-specific persistence unit
    private World world;

    /**
     * Sets up the test environment before each test case.
     * Initializes the WorldDatabaseManager with the test persistence unit and clears existing data
     * from the test database to ensure a clean slate.
     *
     * @throws Exception if database initialization or cleanup fails
     */
    @BeforeEach
    void setUp() throws Exception {
        dbManager = new WorldDatabaseManager(TEST_DB_FILE);
        // Clear existing data to avoid interference between test cases
        EntityManager em = dbManager.getEntityManager();
        em.getTransaction().begin();
        em.createQuery("DELETE FROM Obstacle").executeUpdate();
        em.createQuery("DELETE FROM Robot").executeUpdate();
        em.createQuery("DELETE FROM World").executeUpdate();
        em.getTransaction().commit();
        em.close();
    }

    /**
     * Tests saving an empty world to the database.
     * Verifies that no robots or obstacles are persisted when the world has no entities.
     *
     * @throws Exception if saving or querying the database fails
     */
    @Test
    @DisplayName("AT-DB-01: Save empty world")
    void testSaveEmptyWorld() throws Exception {
        // Create a new world with no robots or obstacles
        world = new World("none");
        JsonObject result = dbManager.saveWorld(world, "EmptyWorld");
        int worldId = result.get("id").getAsInt();

        // Use EntityManager to count persisted entities
        EntityManager em = dbManager.getEntityManager();
        em.getTransaction().begin();
        long robotCount = (long) em.createQuery("SELECT COUNT(r) FROM Robot r WHERE r.world.id = :worldId")
                .setParameter("worldId", worldId)
                .getSingleResult();
        long obstacleCount = (long) em.createQuery("SELECT COUNT(o) FROM Obstacle o WHERE o.world.id = :worldId")
                .setParameter("worldId", worldId)
                .getSingleResult();
        em.getTransaction().commit();
        em.close();

        // Assert that no entities were saved
        assertEquals(0, robotCount, "No robots should be saved");
        assertEquals(0, obstacleCount, "No obstacles should be saved");
    }

    /**
     * Tests saving a world with one robot and one obstacle.
     * Verifies that the correct number of entities is persisted.
     *
     * @throws Exception if saving or querying the database fails
     */
    @Test
    @DisplayName("AT-DB-02: Save 1 robot and 1 obstacle")
    void testSaveOneRobotOneObstacle() throws Exception {
        // Create a world with one robot and one obstacle
        world = new World("none");

        Robot r1 = new Robot("HAL", Direction.NORTH);
        r1.setPosition(new Position(0, 0));
        world.addRobot(r1);

        world.getObstacleList().add(new Obstacle(1, 1, 1, 1, ObstacleType.MOUNTAIN));
        JsonObject result = dbManager.saveWorld(world, "TestWorld");
        int worldId = result.get("id").getAsInt();

        // Verify counts using EntityManager
        EntityManager em = dbManager.getEntityManager();
        em.getTransaction().begin();
        long robotCount = (long) em.createQuery("SELECT COUNT(r) FROM Robot r WHERE r.world.id = :worldId")
                .setParameter("worldId", worldId)
                .getSingleResult();
        long obstacleCount = (long) em.createQuery("SELECT COUNT(o) FROM Obstacle o WHERE o.world.id = :worldId")
                .setParameter("worldId", worldId)
                .getSingleResult();
        em.getTransaction().commit();
        em.close();

        // Assert the expected counts
        assertEquals(1, robotCount, "One robot should be saved");
        assertEquals(1, obstacleCount, "One obstacle should be saved");
    }

    /**
     * Tests saving a world and loading it back to verify state preservation.
     * Ensures robots and obstacles are correctly restored.
     *
     * @throws Exception if saving, loading, or querying the database fails
     */
    @Test
    @DisplayName("AT-DB-03: Save and load world state")
    void testSaveAndLoadWorld() throws Exception {
        // Set up world with one robot and one obstacle
        world = new World("none");

        Robot r1 = new Robot("HAL", Direction.NORTH);
        r1.setPosition(new Position(2, 2));
        world.addRobot(r1);

        world.getObstacleList().add(new Obstacle(5, 5, 4, 4, ObstacleType.LAKE));
        JsonObject saveResult = dbManager.saveWorld(world, "LoadedWorld");
        int worldId = saveResult.get("id").getAsInt();

        // Load and verify the world
        Pair<World, JsonObject> loadedPair = dbManager.loadWorld("LoadedWorld");
        assertNotNull(loadedPair, "Loaded world should not be null");
        World loadedWorld = loadedPair.getFirst();

        assertEquals(1, loadedWorld.getRobots().size(), "Should load one robot");
        Robot loadedRobot = loadedWorld.getRobots().get(0);
        assertEquals("HAL", loadedRobot.getName(), "Robot name should match");
        assertEquals(new Position(2, 2), loadedRobot.getPosition(), "Robot position should match");

        assertEquals(1, loadedWorld.getObstacleList().size(), "Should load one obstacle");
        Obstacle loadedObstacle = loadedWorld.getObstacleList().get(0);
        assertEquals(ObstacleType.LAKE, loadedObstacle.getType(), "Obstacle type should match");
    }

    /**
     * Tests saving a robot with DEAD status.
     * Verifies that the status is correctly persisted.
     *
     * @throws Exception if saving or querying the database fails
     */
    @Test
    @DisplayName("AT-DB-04: Save DEAD robot")
    void testSaveDeadRobot() throws Exception {
        // Create a world with a dead robot
        world = new World("none");

        Robot r1 = new Robot("RIPBOT", Direction.NORTH);
        r1.setPosition(new Position(5, 5));
        r1.setStatus(OperationalStatus.DEAD);
        world.addRobot(r1);

        JsonObject result = dbManager.saveWorld(world, "DeadWorld");
        int worldId = result.get("id").getAsInt();

        // Verify status using EntityManager
        EntityManager em = dbManager.getEntityManager();
        em.getTransaction().begin();
        Robot savedRobot = em.createQuery("SELECT r FROM Robot r WHERE r.world.id = :worldId", Robot.class)
                .setParameter("worldId", worldId)
                .getSingleResult();
        em.getTransaction().commit();
        em.close();

        assertEquals(OperationalStatus.DEAD, savedRobot.getStatus(), "Robot status should be DEAD");
    }

    /**
     * Tests that saving a world with a duplicate robot name fails.
     * Ensures the uniqueness constraint on robot names is enforced.
     *
     * @throws Exception if database operations fail
     */
    @Test
    @DisplayName("AT-DB-05: Duplicate robot name should not be allowed")
    @Disabled
    void testDuplicateRobotNameFails() throws Exception {
        // Set up world with duplicate robot name
        world = new World("none");

        Robot r1 = new Robot("X", Direction.NORTH);
        r1.setPosition(new Position(0, 0));
        world.addRobot(r1);

        dbManager.saveWorld(world, "First");

        Robot r2 = new Robot("X", Direction.NORTH);
        r2.setPosition(new Position(1, 1));
        world.addRobot(r2);

        assertThrows(Exception.class, () -> {
            dbManager.saveWorld(world, "Second");
        }, "Should throw exception due to duplicate robot name");
    }

    /**
     * Tests saving a world with multiple robots and obstacles.
     * Verifies that all entities are correctly persisted.
     *
     * @throws Exception if saving or querying the database fails
     */
    @Test
    @DisplayName("AT-DB-06: Save multiple robots and obstacles")
    void testSaveMultipleRobotsAndObstacles() throws Exception {
        // Create a world with multiple robots and obstacles
        world = new World("none");

        for (int i = 0; i < 3; i++) {
            Robot r = new Robot("Bot" + i, Direction.NORTH);
            r.setPosition(new Position(i, i));
            world.addRobot(r);
        }

        world.getObstacleList().add(new Obstacle(0, 1, 0, 1, ObstacleType.MOUNTAIN));
        world.getObstacleList().add(new Obstacle(2, 2, 2, 2, ObstacleType.LAKE));

        JsonObject result = dbManager.saveWorld(world, "BulkWorld");
        int worldId = result.get("id").getAsInt();

        // Verify counts using EntityManager
        EntityManager em = dbManager.getEntityManager();
        em.getTransaction().begin();
        long robotCount = (long) em.createQuery("SELECT COUNT(r) FROM Robot r WHERE r.world.id = :worldId")
                .setParameter("worldId", worldId)
                .getSingleResult();
        long obstacleCount = (long) em.createQuery("SELECT COUNT(o) FROM Obstacle o WHERE o.world.id = :worldId")
                .setParameter("worldId", worldId)
                .getSingleResult();
        em.getTransaction().commit();
        em.close();

        assertEquals(3, robotCount, "Three robots should be saved");
        assertEquals(2, obstacleCount, "Two obstacles should be saved");
    }

    /**
     * Tests loading a saved world and verifying its data integrity.
     * Ensures robots and obstacles are correctly restored.
     *
     * @throws Exception if saving, loading, or querying the database fails
     */
    @Test
    @DisplayName("AT-DB-07: Load saved world with correct data")
    void testLoadSavedWorld() throws Exception {
        // Set up world with one robot and one obstacle
        world = new World("none");

        Robot hal = new Robot("HAL", Direction.NORTH);
        hal.setPosition(new Position(0, 0));
        world.addRobot(hal);

        world.getObstacleList().add(new Obstacle(1, 1, 1, 1, ObstacleType.MOUNTAIN));

        JsonObject result = dbManager.saveWorld(world, "RestorationTestWorld");
        int worldId = result.get("id").getAsInt();

        // Verify using EntityManager
        EntityManager em = dbManager.getEntityManager();
        em.getTransaction().begin();
        World savedWorld = em.find(World.class, worldId);
        assertNotNull(savedWorld, "Saved world should exist");
        assertEquals("RestorationTestWorld", savedWorld.getName(), "World name should match");

        List<Robot> robots = em.createQuery("SELECT r FROM Robot r WHERE r.world.id = :worldId", Robot.class)
                .setParameter("worldId", worldId)
                .getResultList();
        assertEquals(1, robots.size(), "Should load one robot");
        assertEquals("HAL", robots.get(0).getName(), "Robot name should match");

        List<Obstacle> obstacles = em.createQuery("SELECT o FROM Obstacle o WHERE o.world.id = :worldId", Obstacle.class)
                .setParameter("worldId", worldId)
                .getResultList();
        assertEquals(1, obstacles.size(), "Should load one obstacle");
        assertEquals(ObstacleType.MOUNTAIN, obstacles.get(0).getType(), "Obstacle type should match");
        em.getTransaction().commit();
        em.close();
    }

    /**
     * Tears down the test environment after each test case.
     * Clears all data from the test database and closes the database manager.
     *
     * @throws Exception if cleanup or closing fails
     */
    @AfterEach
    void tearDown() throws Exception {
        EntityManager em = dbManager.getEntityManager();
        em.getTransaction().begin();
        em.createQuery("DELETE FROM Obstacle").executeUpdate();
        em.createQuery("DELETE FROM Robot").executeUpdate();
        em.createQuery("DELETE FROM World").executeUpdate();
        em.getTransaction().commit();
        em.close();
        dbManager.close();
    }
}