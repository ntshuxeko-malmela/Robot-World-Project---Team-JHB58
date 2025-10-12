package acceptance_test;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.infrastructure.config.Config;
import za.co.wethinkcode.robots.domain.maze.Maze;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.infrastructure.persistence.WorldDatabaseManager;
import za.co.wethinkcode.robots.presentation.server.ServerCommandHandler;
import org.json.JSONObject;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static acceptance_test.launchhelpermethods.LaunchTestConstants.*;
import static acceptance_test.launchhelpermethods.LaunchRequestFactory.createValidLaunchRequest;

/**
 * Acceptance tests for launching robots into the world.
 * Updated to use ServerCommandHandler instead of deprecated handleCommandAndGetResponse().
 */
public class LaunchRobotAcceptanceTest {

    private World world;
    private ServerCommandHandler commandHandler;

    @BeforeEach
    void setUp() throws Exception {
        // Configure a 2x2 world with one obstacle at (1,1)
        setConfigField("HEIGHT", 2);
        setConfigField("WIDTH", 2);
        setConfigField("OBSTACLE_MODE", "M-1,1:1,1"); // Mountain at (1,1)

        world = new World(false); // GUI disabled

        // Replace Maze with test Maze
        Maze testMaze = new Maze("M-1,1:1,1");
        assertEquals(1, testMaze.getObstacles().size(), "Test Maze should have one obstacle");
        setField(world, "maze", testMaze);
        setField(world, "obstacleList", testMaze.getObstacles());

        // Initialize ServerCommandHandler with dummy database (not used in launch tests)
        commandHandler = new ServerCommandHandler(world, new WorldDatabaseManager("RobotWorldPU"));
    }

    // ------------------------ Helper Methods ------------------------

    private void setConfigField(String fieldName, Object value) throws Exception {
        Field field = Config.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(null, value);
    }

    private void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = World.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    private boolean isValidPosition(World world, Position position, Robot currentRobot) {
        return world.isNewPositionAllowed(position) &&
                world.getBots().stream()
                        .filter(robot -> !robot.equals(currentRobot)) // Exclude current robot
                        .noneMatch(robot -> robot.getPosition().equals(position));
    }

    // ------------------------ Tests ------------------------

    @Test
    @DisplayName("AT-10.1.1: Test robot launches in random unoccupied position")
    void testRobotLaunchesInRandomUnoccupiedPosition() {
        assertEquals(1, world.getObstacleList().size(), "World should have one obstacle");
        assertTrue(world.getBots().isEmpty(), "World should have no robots initially");

        // Launch robot using ServerCommandHandler
        JsonObject command = createValidLaunchRequest(SOLDIER_TYPE, "Robot1");
        JSONObject result = new JSONObject(
                commandHandler.handleCommand(command, world).toString()
        );

        assertEquals("OK", result.getString("result"), "Launch should be successful");
        JSONObject data = result.getJSONObject("data");
        assertTrue(data.has("x") && data.has("y"), "Response should contain position");
        assertTrue(result.getString("message").contains("launched"), "Message should indicate successful launch");

        Robot launchedRobot = world.getCurrentRobot();
        assertNotNull(launchedRobot, "Robot should be set as current robot");
        Position position = launchedRobot.getPosition();
        assertNotNull(position, "Robot should have a position");
        assertTrue(isValidPosition(world, position, launchedRobot), "Robot should be in a valid position");
        assertFalse(position.equals(new Position(1, 1)), "Robot should not be at obstacle position (1,1)");

        // Acceptance Criteria
        assertEquals(1, world.getBots().size(), "World should contain one robot");
        assertTrue(result.getString("message").contains("Robot 'Robot1'"),
                "Message should contain robot name");
    }

    @Test
    @DisplayName("AT-10.1.2: Test no robots launch in occupied or obstacle positions")
    void testNoLaunchInOccupiedOrObstaclePositions() {
        // Launch first robot
        JsonObject command1 = createValidLaunchRequest(SOLDIER_TYPE, "Robot1");
        JSONObject result1 = new JSONObject(
                commandHandler.handleCommand(command1, world).toString()
        );
        assertEquals("OK", result1.getString("result"), "First launch should be successful");
        Robot firstRobot = world.getCurrentRobot();
        Position firstPosition = firstRobot.getPosition();
        assertTrue(isValidPosition(world, firstPosition, firstRobot));
        assertFalse(firstPosition.equals(new Position(1, 1)), "First robot should not be at obstacle");

        // Launch second robot
        JsonObject command2 = createValidLaunchRequest(SNIPER_TYPE, "Robot2");
        JSONObject result2 = new JSONObject(
                commandHandler.handleCommand(command2, world).toString()
        );
        assertEquals("OK", result2.getString("result"), "Second launch should be successful");
        Robot secondRobot = world.getCurrentRobot();
        Position secondPosition = secondRobot.getPosition();
        assertTrue(isValidPosition(world, secondPosition, secondRobot), "Second robot should be in valid position");
        assertFalse(secondPosition.equals(new Position(1, 1)), "Second robot should not be at obstacle");
        assertFalse(secondPosition.equals(firstPosition), "Second robot should not be at first robot's position");

        // Acceptance Criteria
        assertEquals(2, world.getBots().size(), "World should contain two robots");
        assertNotEquals(firstPosition, secondPosition, "Robots should have different positions");
    }

    @Test
    @DisplayName("AT-10.1.3: Test error response when world is full")
    void testErrorResponseWhenWorldIsFull() {
        // Fill the world with robots
        List<Position> validPositions = List.of(new Position(0, 0), new Position(0, 1), new Position(1, 0));
        for (int i = 0; i < validPositions.size(); i++) {
            JsonObject command = createValidLaunchRequest(SOLDIER_TYPE, "Robot" + (i + 1));
            JSONObject result = new JSONObject(
                    commandHandler.handleCommand(command, world).toString()
            );
            assertEquals("OK", result.getString("result"), "Launch " + (i + 1) + " should succeed");
            Robot robot = world.getCurrentRobot();
            assertTrue(isValidPosition(world, robot.getPosition(), robot), "Robot should be in valid position");
        }
        assertEquals(3, world.getBots().size(), "World should have three robots");

        // Attempt to launch one more robot
        JsonObject command = createValidLaunchRequest(HITBOT_TYPE, "Robot4");
        JSONObject result = new JSONObject(
                commandHandler.handleCommand(command, world).toString()
        );

        assertEquals("ERROR", result.getString("result"), "Launch should fail when world is full");
        assertTrue(result.getString("message").contains("No space"), "Message should indicate world is full");
        assertEquals(3, world.getBots().size(), "World should still contain three robots");
    }
}
