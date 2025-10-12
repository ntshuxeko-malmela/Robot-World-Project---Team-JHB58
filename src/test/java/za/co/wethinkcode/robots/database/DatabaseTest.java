package za.co.wethinkcode.robots.database;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.*;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.infrastructure.persistence.WorldDatabaseManager;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for {@link WorldDatabaseManager} using a transient, in-memory SQLite database.
 * <p>
 * These tests validate full CRUD operations on the {@link World}, {@link Robot}, and {@link Obstacle} entities.
 * <ul>
 *     <li>CREATE — persist a world with robots and obstacles</li>
 *     <li>READ — load worlds by name and via current world retrieval</li>
 *     <li>UPDATE — rename a persisted world</li>
 *     <li>DELETE — remove a world from the database</li>
 * </ul>
 * <p>
 * The persistence unit "robotWorldsTestPU" (see <code>persistence.xml</code>)
 * uses <code>jdbc:sqlite::memory:</code> for fast, isolated, non-persistent tests.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class DatabaseTest {

    private WorldDatabaseManager worldDb;
    private static final String TEST_WORLD_NAME = "integration-test-world";

    /**
     * Initializes an in-memory database using the "robotWorldsTestPU" persistence unit.
     */
    @BeforeAll
    void setUp() {
        worldDb = new WorldDatabaseManager("robotWorldsTestPU");
        assertNotNull(worldDb.getEntityManager(), "EntityManager should be available during setup");
    }

    /**
     * Closes the database connection after all tests have executed.
     */
    @AfterAll
    void tearDown() {
        if (worldDb != null) {
            try {
                worldDb.close();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * CREATE test:
     * Creates a new {@link World}, adds a {@link Robot} and {@link Obstacle},
     * persists it using {@link WorldDatabaseManager#saveWorld(World, String)},
     * and validates the returned JSON structure.
     */
    @Test
    @Order(1)
    @DisplayName("CREATE: save a world with robot and obstacle, then verify persisted JSON")
    void createWorldWithEntities() throws Exception {
        World world = new World(false); // no GUI
        world.setName(TEST_WORLD_NAME);

        // Add a robot
        Robot r = new Robot("TestBot", "soldier");
        world.addRobot(r);

        // Add an obstacle
        Obstacle o = new Obstacle(2, 2, 3, ObstacleType.MOUNTAIN);
        o.setWorld(world);
        world.getObstacleList().add(o);

        // Persist world
        JsonObject savedJson = worldDb.saveWorld(world, TEST_WORLD_NAME);
        assertNotNull(savedJson, "Saved JSON should not be null");
        assertEquals(TEST_WORLD_NAME, savedJson.get("name").getAsString(), "World name should match");

        JsonArray robots = savedJson.getAsJsonArray("robots");
        assertNotNull(robots, "Saved JSON should include a robots array");
        assertTrue(robots.toString().contains("TestBot"), "Saved world JSON should contain TestBot");
    }

    /**
     * READ test:
     * Verifies that a previously saved world can be loaded by name and
     * also retrieved as the current world.
     */
    @Test
    @Order(2)
    @DisplayName("READ: load world by name and getCurrentWorld")
    void readWorlds() throws Exception {
        var pair = worldDb.loadWorld(TEST_WORLD_NAME);
        assertNotNull(pair, "loadWorld should return non-null for existing world");

        World loadedWorld = pair.getFirst();
        JsonObject loadedJson = pair.getSecond();
        assertNotNull(loadedWorld, "Loaded world object should not be null");
        assertEquals(TEST_WORLD_NAME, loadedWorld.getName(), "Loaded world name should match");
        assertEquals(TEST_WORLD_NAME, loadedJson.get("name").getAsString(), "Loaded JSON should have correct name");

        JsonObject current = worldDb.getCurrentWorld();
        assertNotNull(current, "getCurrentWorld should return JSON for the most recent world");
        assertEquals(TEST_WORLD_NAME, current.get("name").getAsString());
    }

    /**
     * UPDATE test:
     * Renames an existing world and verifies that the update persists in the database.
     */
    @Test
    @Order(3)
    @DisplayName("UPDATE: rename world and verify database update")
    void updateWorldName() throws Exception {
        String newName = TEST_WORLD_NAME + "-renamed";

        var pair = worldDb.loadWorld(TEST_WORLD_NAME);
        assertNotNull(pair, "Existing world must be present for update");

        World w = pair.getFirst();
        JsonObject updatedJson = worldDb.saveWorld(w, newName);
        assertNotNull(updatedJson, "Updated JSON should not be null");
        assertEquals(newName, updatedJson.get("name").getAsString(), "Updated name should match");

        assertNull(worldDb.getWorldByName(TEST_WORLD_NAME), "Old world name should not be found after rename");
        assertNotNull(worldDb.getWorldByName(newName), "New world name should exist after rename");

        // Revert back for delete test
        worldDb.saveWorld(w, TEST_WORLD_NAME);
    }

    /**
     * DELETE test:
     * Deletes a world by name and verifies that it can no longer be retrieved.
     */
    @Test
    @Order(4)
    @DisplayName("DELETE: remove persisted world from the database")
    void deleteWorld() throws Exception {
        boolean deleted = worldDb.deleteWorld(TEST_WORLD_NAME);
        assertTrue(deleted, "deleteWorld should return true when deletion succeeds");

        assertNull(worldDb.getWorldByName(TEST_WORLD_NAME), "Deleted world should not be retrievable");
    }

    /**
     * Utility test:
     * Ensures that the JPA {@link jakarta.persistence.EntityManager} is available and can be closed.
     */
    @Test
    @Order(5)
    @DisplayName("UTILITY: verify EntityManager is available")
    void entityManagerAvailable() {
        var em = worldDb.getEntityManager();
        assertNotNull(em, "EntityManager should be available");
        em.close();
    }
}
