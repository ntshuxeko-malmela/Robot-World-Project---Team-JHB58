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
 * Additional acceptance tests for the robot look command in a 2x2 world under AT-11.1: Look.
 * Verifies detection of obstacles and robots at 1 step away, ensuring correct response format.
 * Tests are performed in-memory without JPA persistence.
 */
public class WorldLookAdditionalTests {

    private World world;

    /**
     * Sets up a 2x2 world configuration before all tests.
     */
    @BeforeAll
    static void setupWorldConfig() {
        Config.WIDTH = 2;
        Config.HEIGHT = 2;
    }

    /**
     * Initializes a fresh world instance before each test, with GUI disabled and no initial obstacles/robots.
     */
    @BeforeEach
    void setup() {
        world = new World(false);
        world.getObstacleList().clear();
    }

    /**
     * Verifies that the look command detects an obstacle 1 step away in a 2x2 world.
     * Test Steps:
     * - Set up a 2x2 world with a robot at (0,0) facing NORTH and an obstacle at (0,1).
     * - Issue look command.
     * - Verify response contains "mountain" at distance 1.
     * Acceptance Criteria: Obstacle detected, distance is 1, response format is correct.
     */
    @DisplayName("Verify look command detects obstacle 1 step away")
    @Test
    void verifyLookDetectsObstacleOneStepAway() {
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
        assertEquals(1, objects.size(), "Should report one obstacle.");
        JsonObject obj = objects.get(0).getAsJsonObject();
        assertEquals("mountain", obj.get("type").getAsString(), "Type should be mountain.");
        assertEquals(1, obj.get("distance").getAsInt(), "Distance should be 1.");
    }

    /**
     * Verifies that the look command detects one obstacle and one robot 1 step away in a 2x2 world.
     * Note: Scenario specifies three robots, but a 2x2 world limits positions; testing with one robot at (1,0).
     * Test Steps:
     * - Set up a 2x2 world with a robot at (0,0) facing NORTH, obstacle at (0,1), robot at (1,0).
     * - Issue look command NORTH and EAST.
     * - Verify responses contain one obstacle (NORTH) and one robot (EAST) at distance 1.
     * Acceptance Criteria: Obstacle and robot detected, distances are 1, response format is correct.
     */
    @DisplayName("Verify look command detects obstacle and robot 1 step away")
    @Test
    void verifyLookDetectsObstacleAndRobot() {
        // Setup main robot
        Robot robot = new Robot("TestRobot", "soldier");
        robot.setPosition(new Position(0, 0));
        robot.setCurrentDirection(Direction.NORTH);
        world.addRobot(robot);
        world.setCurrentRobot(robot);

        // Setup obstacle at (0,1)
        Obstacle obstacle = new Obstacle(0, 1, 0, 1, ObstacleType.MOUNTAIN);
        obstacle.setWorld(world);
        world.getObstacleList().add(obstacle);

        // Setup robot at (1,0)
        Robot otherRobot = new Robot("OtherRobot", "soldier");
        otherRobot.setPosition(new Position(1, 0));
        otherRobot.setStatus(OperationalStatus.NORMAL);
        world.addRobot(otherRobot);

        // Issue look NORTH
        JsonArray objectsNorth = world.getObjectsInDirection(robot);

        // Change direction to EAST and look
        robot.setCurrentDirection(Direction.EAST);
        JsonArray objectsEast = world.getObjectsInDirection(robot);

        // Assertions for NORTH
        assertEquals(1, objectsNorth.size(), "Should report one obstacle NORTH.");
        JsonObject objNorth = objectsNorth.get(0).getAsJsonObject();
        assertEquals("mountain", objNorth.get("type").getAsString(), "NORTH type should be mountain.");
        assertEquals(1, objNorth.get("distance").getAsInt(), "NORTH distance should be 1.");

        // Assertions for EAST
        assertEquals(1, objectsEast.size(), "Should report one robot EAST.");
        JsonObject objEast = objectsEast.get(0).getAsJsonObject();
        assertEquals("robot", objEast.get("type").getAsString(), "EAST type should be robot.");
        assertEquals(1, objEast.get("distance").getAsInt(), "EAST distance should be 1.");
    }
}