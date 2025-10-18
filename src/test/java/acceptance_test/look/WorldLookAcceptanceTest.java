package acceptance_test.look;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.domain.model.Direction;
import za.co.wethinkcode.robots.domain.model.OperationalStatus;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.infrastructure.config.Config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Acceptance tests for the robot look command functionality in a 2x2 world.
 * These tests verify that the look command correctly identifies obstacles and robots in the robot's field of view,
 * reports accurate distances, and only considers objects in direct lines (non-diagonal) along the current direction.
 * Tests are performed in-memory without using JPA persistence.
 */
public class WorldLookAcceptanceTest {

    private World world;

    /**
     * Sets up configuration for a 2x2 world size before all tests.
     * This ensures a controlled environment as specified in the user story.
     */
    @BeforeAll
    static void setupWorldConfig() {
        Config.WIDTH = 2;
        Config.HEIGHT = 2;
    }

    /**
     * Initializes a fresh world instance before each test.
     * GUI is disabled, and the world is created without any initial obstacles or robots.
     */
    @BeforeEach
    void setup() {
        world = new World(false);
        // Clear any default obstacles from maze (assuming maze adds none by default)
        world.getObstacleList().clear();
    }

    /**
     * Verify that the look command identifies an obstacle in the robot's field of view at the correct distance.
     * Test Steps:
     * - Place robot at (0,0) facing NORTH in a 2x2 world.
     * - Place a mountain obstacle at (0,1) [single square].
     * - Issue look and check response.
     * Expected: Reports "mountain" at distance 1.
     */
    @DisplayName("Verify look command identifies obstacle at correct distance")
    @Test
    void verifyLookIdentifiesObstacle() {
        // Setup robot
        Robot robot = new Robot("TestRobot", "soldier");
        robot.setPosition(new Position(0, 0));
        robot.setCurrentDirection(Direction.NORTH);
        world.addRobot(robot);
        world.setCurrentRobot(robot);

        // Setup obstacle at (0,1)
        Obstacle obstacle = new Obstacle(0, 1, 0, 1, ObstacleType.MOUNTAIN);
        obstacle.setWorld(world);
        world.getObstacleList().add(obstacle);

        // Issue look
        JsonArray objects = world.getObjectsInDirection(robot);

        // Assertions
        assertEquals(1, objects.size(), "Should report one object.");
        JsonObject obj = objects.get(0).getAsJsonObject();
        assertEquals("mountain", obj.get("type").getAsString(), "Type should be mountain.");
        assertEquals(1, obj.get("distance").getAsInt(), "Distance should be 1.");
    }

    /**
     * Verify that the look command identifies another robot in the robot's field of view at the correct distance.
     * Test Steps:
     * - Place main robot at (0,0) facing NORTH in a 2x2 world.
     * - Place another robot at (0,1).
     * - Issue look and check response.
     * Expected: Reports "robot" at distance 1.
     */
    @DisplayName("Verify look command identifies robot at correct distance")
    @Test
    void verifyLookIdentifiesRobot() {
        // Setup main robot
        Robot robot = new Robot("TestRobot", "soldier");
        robot.setPosition(new Position(0, 0));
        robot.setCurrentDirection(Direction.NORTH);
        world.addRobot(robot);
        world.setCurrentRobot(robot);

        // Setup another robot at (0,1)
        Robot otherRobot = new Robot("OtherRobot", "soldier");
        otherRobot.setPosition(new Position(0, 1));
        otherRobot.setStatus(OperationalStatus.NORMAL);
        world.addRobot(otherRobot);

        // Issue look
        JsonArray objects = world.getObjectsInDirection(robot);

        // Assertions
        assertEquals(1, objects.size(), "Should report one object.");
        JsonObject obj = objects.get(0).getAsJsonObject();
        assertEquals("robot", obj.get("type").getAsString(), "Type should be robot.");
        assertEquals(1, obj.get("distance").getAsInt(), "Distance should be 1.");
    }

    /**
     * Verify that the look command does not report objects on diagonal paths.
     * Test Steps:
     * - Place robot at (0,0) facing NORTH in a 2x2 world.
     * - Place another robot at (1,1) [diagonal].
     * - Issue look and check response.
     * Expected: No objects reported (empty response).
     */
    @DisplayName("Verify look command excludes objects on diagonal paths")
    @Test
    void verifyLookDoesNotReportDiagonalObjects() {
        // Setup robot
        Robot robot = new Robot("TestRobot", "soldier");
        robot.setPosition(new Position(0, 0));
        robot.setCurrentDirection(Direction.NORTH);
        world.addRobot(robot);
        world.setCurrentRobot(robot);

        // Setup diagonal robot at (1,1)
        Robot diagonalRobot = new Robot("DiagonalRobot", "soldier");
        diagonalRobot.setPosition(new Position(1, 1));
        diagonalRobot.setStatus(OperationalStatus.NORMAL);
        world.addRobot(diagonalRobot);

        // Issue look
        JsonArray objects = world.getObjectsInDirection(robot);

        // Assertions
        assertTrue(objects.isEmpty(), "Should report no objects for diagonal positions.");
    }

    /**
     * Verify that the look command stops at world boundaries and does not report out-of-bounds.
     * Test Steps:
     * - Place robot at (0,1) facing NORTH in a 2x2 world (top edge).
     * - No objects in view.
     * - Issue look and check response.
     * Expected: Empty response (cannot look beyond y=1).
     */
    @DisplayName("Verify look command respects world boundaries")
    @Test
    void verifyLookRespectsWorldBoundaries() {
        // Setup robot near boundary
        Robot robot = new Robot("TestRobot", "soldier");
        robot.setPosition(new Position(0, 1));
        robot.setCurrentDirection(Direction.NORTH);
        world.addRobot(robot);
        world.setCurrentRobot(robot);

        // Issue look
        JsonArray objects = world.getObjectsInDirection(robot);

        // Assertions
        assertTrue(objects.isEmpty(), "Should report no objects beyond world boundaries.");
    }

    /**
     * Verify that the look command correctly handles an empty field of view in a 2x2 world.
     * Test Steps:
     * - Place robot at (0,0) facing NORTH in a 2x2 world.
     * - No obstacles or robots at (0,1).
     * - Issue look and check response.
     * Expected: Empty response.
     */
    @DisplayName("Verify look command handles empty field of view")
    @Test
    void verifyLookHandlesEmptyFieldOfView() {
        // Setup robot
        Robot robot = new Robot("TestRobot", "soldier");
        robot.setPosition(new Position(0, 0));
        robot.setCurrentDirection(Direction.NORTH);
        world.addRobot(robot);
        world.setCurrentRobot(robot);

        // Issue look
        JsonArray objects = world.getObjectsInDirection(robot);

        // Assertions
        assertTrue(objects.isEmpty(), "Should report no objects when field of view is empty.");
    }
}