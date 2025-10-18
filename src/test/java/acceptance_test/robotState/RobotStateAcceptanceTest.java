package acceptance_test.robotState;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.infrastructure.config.Config;
import za.co.wethinkcode.robots.domain.maze.Maze;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.domain.model.OperationalStatus;
import za.co.wethinkcode.robots.domain.model.Direction;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Acceptance tests for verifying the robot state reporting functionality.
 * Ensures that the robot's position, direction, type, shields, shots, and status
 * are correctly reported in JSON format.
 */
public class RobotStateAcceptanceTest {

    private World world;
    private Robot testRobot;

    /**
     * Setup method to initialize the world and test robot before each test case.
     *
     * @throws Exception if reflection fails
     */
    @BeforeEach
    void setUp() throws Exception {
        // Configure world parameters
        setConfigField("HEIGHT", 20);
        setConfigField("WIDTH", 20);
        setConfigField("OBSTACLE_MODE", "BP-10,10:11,11"); // Single bottomless pit
        setConfigField("MAX_SHOTS", 3); // Matches soldier type
        setConfigField("MAX_SHIELD", 3); // Matches soldier type

        // Initialize world without GUI
        world = new World(false);

        // Set a custom maze with one obstacle
        Maze testMaze = new Maze("BP-10,10:11,11");
        assertEquals(1, testMaze.getObstacles().size(), "Test Maze should have one obstacle");
        setField(world, "maze", testMaze);
        setField(world, "obstacleList", testMaze.getObstacles());

        // Add a robot at (5,5) facing EAST
        testRobot = createTestRobot("TestBot", new Position(5, 5));
        testRobot.setCurrentDirection(Direction.EAST);
        world.addRobot(testRobot);
        world.setCurrentRobot(testRobot);
    }

    /**
     * Helper to set static Config fields using reflection.
     *
     * @param fieldName the name of the field
     * @param value     the value to set
     * @throws Exception if reflection fails
     */
    private void setConfigField(String fieldName, Object value) throws Exception {
        Field field = Config.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(null, value);
    }

    /**
     * Helper to set instance fields using reflection.
     *
     * @param target    the object to modify
     * @param fieldName the field name
     * @param value     the value to set
     * @throws Exception if reflection fails
     */
    private void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    /**
     * Helper to create a Robot for testing purposes.
     *
     * @param name     robot name
     * @param position initial position
     * @return a configured Robot instance
     */
    private Robot createTestRobot(String name, Position position) {
        Robot robot = new Robot(name, "soldier");
        robot.setPosition(position);
        return robot;
    }

    // ============================================================
    // Test: State request for a valid robot
    // ============================================================

    @Test
    @DisplayName("AT-4.1.1: Test state request for a valid robot")
    void testRobotStateRequest() {
        // Pre-conditions
        assertEquals(new Position(5, 5), testRobot.getPosition(), "Robot should be at (5,5)");
        assertEquals(Direction.EAST, testRobot.getCurrentDirection(), "Robot should face EAST");
        assertEquals(OperationalStatus.NORMAL, testRobot.getStatus(), "Robot status should be NORMAL");
        assertEquals("soldier", testRobot.getType(), "Robot type should be soldier");
        assertEquals(testRobot, world.getCurrentRobot(), "Current robot should be TestBot");

        // When requesting robot state
        JsonObject state = testRobot.state(); // Already a JsonObject

        // Then the state JSON should contain correct fields
        JsonArray position = state.getAsJsonArray("position");
        assertNotNull(position, "Position should be present in state");
        assertEquals(2, position.size(), "Position should be an array of [x, y]");
        assertEquals(5, position.get(0).getAsInt(), "Position x should be 5");
        assertEquals(5, position.get(1).getAsInt(), "Position y should be 5");

        assertEquals("soldier", state.get("make").getAsString(), "Type should be soldier");
        assertEquals("EAST", state.get("direction").getAsString(), "Direction should be EAST");
        assertEquals(3, state.get("shields").getAsInt(), "Shields should be 3 for soldier");
        assertEquals(3, state.get("shots").getAsInt(), "Shots should be 3 for soldier");
        assertEquals("NORMAL", state.get("status").getAsString(), "Status should be NORMAL");
    }
}
