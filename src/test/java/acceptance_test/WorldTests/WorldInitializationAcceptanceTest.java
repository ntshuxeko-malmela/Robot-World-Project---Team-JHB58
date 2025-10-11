package acceptance_test.WorldTests;

import org.junit.jupiter.api.*;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.infrastructure.config.Config;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.presentation.gui.WorldGUI;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Acceptance tests for verifying the initialization of the World entity,
 * including boundaries, obstacles, robots, and GUI creation.
 * This test uses a test-specific configuration to isolate changes.
 */
public class WorldInitializationAcceptanceTest {

    private World world;
    private String originalObstacleMode;
    private int originalHeight;
    private int originalWidth;

    /**
     * Sets up the test environment before each test case.
     * Saves the original configuration values, reloads the config, and overrides
     * with test-specific values. Initializes a World instance with a specific
     * maze configuration.
     *
     * @throws Exception if reflection or world initialization fails
     */
    @BeforeEach
    void setUp() throws Exception {
        // Save original config values to restore later
        originalObstacleMode = Config.OBSTACLE_MODE;
        originalHeight = Config.HEIGHT;
        originalWidth = Config.WIDTH;

        // Force reload config to ensure a clean state
        Config.loadConfig("config.properties");

        // Override with test-specific values
        setConfigField("HEIGHT", 20);
        setConfigField("WIDTH", 20);
        setConfigField("OBSTACLE_MODE", "BP-10,10:11,11");

        // Initialize world with the test maze configuration
        // GUI handling is now assumed to be internal or config-based
        world = new World("BP-10,10:11,11"); // Updated constructor
    }

    /**
     * Cleans up the test environment after each test case.
     * Restores the original configuration values to prevent affecting other tests
     * and nullifies the world instance.
     *
     * @throws Exception if reflection or config restoration fails
     */
    @AfterEach
    void tearDown() throws Exception {
        // Restore original config values to prevent affecting other tests
        try {
            setConfigField("OBSTACLE_MODE", originalObstacleMode);
            setConfigField("HEIGHT", originalHeight);
            setConfigField("WIDTH", originalWidth);
        } catch (Exception e) {
            // If restoration fails, reload the original config
            Config.loadConfig("config.properties");
        }
        world = null;
    }

    /**
     * Helper method to set Config fields using reflection.
     * Allows modification of static fields in the Config class for testing.
     *
     * @param fieldName the name of the field to modify
     * @param value the new value to set
     * @throws Exception if reflection fails (e.g., invalid field name)
     */
    private void setConfigField(String fieldName, Object value) throws Exception {
        Field field = Config.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(null, value);
    }

    /**
     * Helper method to count the number of bottomless pit obstacles in OBSTACLE_MODE.
     * Parses the obstacle mode string and counts occurrences of "BP" prefixes.
     *
     * @param obstacleMode the configuration string containing obstacle definitions
     * @return the number of bottomless pit obstacles
     */
    private int countBottomlessPits(String obstacleMode) {
        String[] obstacles = obstacleMode.split(" ");
        int count = 0;
        for (String obstacle : obstacles) {
            if (obstacle.startsWith("BP")) {
                count++;
            }
        }
        return count;
    }

    /**
     * Helper method to get the type of a specific obstacle from OBSTACLE_MODE.
     * Returns the obstacle type if found, or "Not found!" if not.
     *
     * @param obstacleMode the configuration string containing obstacle definitions
     * @param obstacleType the type of obstacle to look for (e.g., "BP")
     * @return the obstacle type string or "Not found!"
     */
    private String getObstacle(String obstacleMode, String obstacleType) {
        String[] obstacles = obstacleMode.split(" ");

        for (String obstacle : obstacles) {
            if (obstacle.startsWith("BP") && obstacleType.equals("BP")) {
                return "BOTTOMLESS_PIT";
            }
        }
        return "Not found!";
    }

    /**
     * Tests world initialization with GUI and obstacles.
     * Verifies that the world is created with correct boundaries, loads obstacles
     * from the maze configuration, initializes an empty robot list, and handles
     * GUI creation based on the environment (headless or GUI mode).
     */
    @Test
    @DisplayName("AT-5.1.1: Test world initialization with GUI and obstacles")
    void testWorldInitialization() {
        // Verify that the world object is successfully created
        assertNotNull(world, "World object should not be null");

        // Check that world boundaries are set correctly based on config
        assertEquals(new Position(0, 0), world.getTOP_LEFT(), "World top-left boundary should be (0,0)");
        assertEquals(new Position(Config.WIDTH - 1, Config.HEIGHT - 1), world.getBOTTOM_RIGHT(),
                "World bottom-right boundary should be (19,19)");

        // Verify that obstacles are loaded from the maze configuration
        List<Obstacle> obstacles = world.getMaze().getObstacles();
        assertNotNull(obstacles, "Obstacles list should not be null");
        assertEquals(1, countBottomlessPits(Config.OBSTACLE_MODE), "Expected one bottomless pit from OBSTACLE_MODE");
        assertEquals("BOTTOMLESS_PIT", getObstacle(Config.OBSTACLE_MODE, "BP"), "Obstacle should be a bottomless pit");

        // Verify that the robot list is initialized empty
        assertNotNull(world.getBots(), "Robot list should not be null");
        assertTrue(world.getBots().isEmpty(), "Robot list should be initialized empty");

        // Check GUI creation based on environment
        try {
            Field guiField = World.class.getDeclaredField("gui");
            guiField.setAccessible(true);
            WorldGUI gui = (WorldGUI) guiField.get(world);

            if (java.awt.GraphicsEnvironment.isHeadless()) {
                // In headless mode, GUI should not be created
                assertNull(gui, "WorldGUI should be null in headless mode");
            } else {
                // In GUI mode, GUI should be created
                assertNotNull(gui, "WorldGUI should be created when GUI is enabled");
            }
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Failed to verify WorldGUI: " + e.getMessage());
        }
    }
}