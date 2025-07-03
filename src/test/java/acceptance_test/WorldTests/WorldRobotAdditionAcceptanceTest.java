package acceptance_test.WorldTests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.Position;
import za.co.wethinkcode.robots.config.Config;
import za.co.wethinkcode.robots.maze.Maze;
import za.co.wethinkcode.robots.obstacle.Obstacle;
import za.co.wethinkcode.robots.robot.Robot;
import za.co.wethinkcode.robots.world.World;
import za.co.wethinkcode.robots.world.WorldGUI;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Test class for robot addition acceptance tests
public class WorldRobotAdditionAcceptanceTest {

    private World world;

    // Setup method to initialize the world with consistent configuration
    @BeforeEach
    void setUp() throws Exception {
        // Set configuration before World init
        setConfigField("HEIGHT", 20);
        setConfigField("WIDTH", 20);
        setConfigField("OBSTACLE_MODE", "BP-10,10:11,11"); // Single bottomless pit

        // Initialize world with GUI enabled
        world = new World(true);

        // Set test-specific Maze to ensure single obstacle
        Maze testMaze = new Maze("BP-10,10:11,11");
        assertEquals(1, testMaze.getObstacles().size(), "Test Maze should have one obstacle");
        setField(world, "maze", testMaze);
        setField(world, "obstacleList", testMaze.getObstacles());
    }

    // Helper method to set Config fields using reflection
    private void setConfigField(String fieldName, Object value) throws Exception {
        Field field = Config.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(null, value);
    }

    // Helper method to set World fields using reflection
    private void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = World.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    // Helper method to create a Robot for testing
    private Robot createTestRobot(String name, Position position) {
        Robot robot = new Robot(name, "soldier"); // Use soldier type
        robot.setPosition(position); // Set position after creation
        return robot;
    }

    // ========================================
    // Scenario b: Robot addition to world
    // ========================================
    @Test
    @DisplayName("AT-5.1.2: Test adding a robot to the world with available space")
    void testRobotAddition() {
        // Given a world exists with available space
        int initialRobotCount = world.getBots().size();
        assertEquals(0, initialRobotCount, "World should start with no robots");

        // When a new robot is added to the world
        Position robotPosition = new Position(5, 5); // Valid position (not on obstacle)
        assertTrue(world.isLaunchAllowed(robotPosition), "Position (5,5) should be valid for robot");
        Robot robot = createTestRobot("TestBot", robotPosition);
        world.addRobot(robot);

        // Then the robot should be added to the robot list
        List<Robot> robots = world.getBots();
        assertNotNull(robots, "Robot list should not be null");
        assertEquals(1, robots.size(), "Robot list should contain one robot");
        assertEquals(robot, robots.get(0), "Robot list should contain the added robot");
        assertEquals("TestBot", robots.get(0).getName(), "Robot should have correct name");

        // And the robot should be assigned a valid position
        Position assignedPosition = robots.get(0).getPosition();
        assertNotNull(assignedPosition, "Robot position should not be null");
        assertTrue(assignedPosition.isIn(world.getTOP_LEFT(), world.getBOTTOM_RIGHT()),
                "Robot position should be within world boundaries (0,0 to 19,19)");
        boolean isPositionValid = true;
        for (Obstacle obstacle : world.getMaze().getObstacles()) {
            if (obstacle.blocksPosition(assignedPosition)) {
                isPositionValid = false;
                break;
            }
        }
        assertTrue(isPositionValid, "Robot position should not be on the obstacle at (10,10:11,11)");
        assertEquals(robotPosition, assignedPosition, "Robot position should be (5,5)");

        // And if GUI is enabled, the GUI should be updated
        try {
            Field guiField = World.class.getDeclaredField("gui");
            guiField.setAccessible(true);
            WorldGUI gui = (WorldGUI) guiField.get(world);
            assertNotNull(gui, "WorldGUI should be created when GUI is enabled");
            // Note: gui.update() called in addRobot; cannot directly verify without mocking
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Failed to verify WorldGUI: " + e.getMessage());
        }

        // And the robot count should increase by one
        assertEquals(initialRobotCount + 1, robots.size(), "Robot count should increase from 0 to 1");
    }
}