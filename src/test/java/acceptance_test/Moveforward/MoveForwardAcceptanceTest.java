package acceptance_test.Moveforward;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.infrastructure.config.Config;
import za.co.wethinkcode.robots.domain.maze.Maze;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.domain.world.IWorldDataAccess;
import za.co.wethinkcode.robots.infrastructure.persistence.WorldDatabaseManager;
import za.co.wethinkcode.robots.presentation.server.ServerCommandHandler;
import org.json.JSONObject;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Acceptance tests for moving a robot forward in a world.
 * Updated to use ServerCommandHandler instead of deprecated handleCommandAndGetResponse().
 */
public class MoveForwardAcceptanceTest {

    private World world;
    private Robot testRobot;
    private ServerCommandHandler commandHandler;

    @BeforeEach
    void setUp() throws Exception {
        // Configure a 2x2 world with no obstacles
        setConfigField("HEIGHT", 2);
        setConfigField("WIDTH", 2);
        setConfigField("OBSTACLE_MODE", "none");

        world = new World(false); // GUI disabled

        // Replace Maze with empty test Maze
        Maze testMaze = new Maze("none");
        assertEquals(0, testMaze.getObstacles().size(), "Test Maze should have no obstacles");
        setField(world, "maze", testMaze);
        setField(world, "obstacleList", testMaze.getObstacles());

        // Add test robot at (0,0)
        testRobot = createTestRobot("HAL", new Position(0, 0));
        world.addRobot(testRobot);
        world.setCurrentRobot(testRobot);

        // Initialize ServerCommandHandler with dummy database (not used in move tests)
        IWorldDataAccess dummyDb = new WorldDatabaseManager("RobotWorldPU");
        commandHandler = new ServerCommandHandler(world, (WorldDatabaseManager) dummyDb);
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

    private Robot createTestRobot(String name, Position position) {
        Robot robot = new Robot(name, "hitbot");
        robot.setPosition(position);
        return robot;
    }

    // ------------------------ Tests ------------------------

    @Test
    @DisplayName("AT-9.1: Test robot move forward")
    void testMoveForward() {
        // Precondition checks
        assertEquals(new Position(0, 0), testRobot.getPosition(), "Robot should start at (0,0)");
        assertEquals(testRobot, world.getCurrentRobot(), "Current robot should be HAL");

        // Create command JSON
        JSONObject command = new JSONObject();
        command.put("command", "forward");
        command.put("robot", "HAL");
        command.put("steps", 1);

        // Execute the command via ServerCommandHandler
        JSONObject result = new JSONObject(
                commandHandler.handleCommand(new JsonObject().getAsJsonObject(command.toString()), world).toString()
        );

        // Verify response
        assertEquals("OK", result.getString("result"), "Response should be OK");
        JSONObject data = result.getJSONObject("data");
        assertEquals(0, data.getInt("x"), "Robot should not change x-coordinate");
        assertEquals(1, data.getInt("y"), "Robot should move to y=1");
        assertTrue(result.getString("message").contains("Moved forward"), "Message should indicate move");

        // Verify robot's position in the world
        assertEquals(new Position(0, 1), testRobot.getPosition(), "Robot position should be (0,1)");
    }

    @Test
    @DisplayName("AT-9.1: Test robot move forward at edge")
    void testMoveForwardAtEdge() throws Exception {
        // Reconfigure for a 1x1 world
        setConfigField("HEIGHT", 1);
        setConfigField("WIDTH", 1);
        setConfigField("OBSTACLE_MODE", "none");

        world = new World(false);
        Maze testMaze = new Maze("none");
        setField(world, "maze", testMaze);
        setField(world, "obstacleList", testMaze.getObstacles());

        testRobot = createTestRobot("HAL", new Position(0, 0));
        world.addRobot(testRobot);
        world.setCurrentRobot(testRobot);

        commandHandler = new ServerCommandHandler(world, new WorldDatabaseManager("RobotWorldPU"));

        // Create command JSON: move 5 steps
        JSONObject command = new JSONObject();
        command.put("command", "forward");
        command.put("robot", "HAL");
        command.put("steps", 5);

        // Execute the command
        JSONObject result = new JSONObject(
                commandHandler.handleCommand(new JsonObject().getAsJsonObject(command.toString()), world).toString()
        );

        // Verify response: robot should stay at (0,0) and message indicates edge
        assertEquals("OK", result.getString("result"), "Response should be OK");
        JSONObject data = result.getJSONObject("data");
        assertEquals(0, data.getInt("x"));
        assertEquals(0, data.getInt("y"));
        assertTrue(result.getString("message").contains("edge"), "Message should indicate edge");

        // Verify robot's position
        assertEquals(new Position(0, 0), testRobot.getPosition(), "Robot position should remain at (0,0)");
    }
}