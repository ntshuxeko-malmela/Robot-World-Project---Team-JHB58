package acceptance_test.Moveforward;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.domain.model.Direction;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.infrastructure.config.Config;
import za.co.wethinkcode.robots.domain.maze.Maze;
import za.co.wethinkcode.robots.presentation.server.ServerCommandHandler;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Acceptance test for moving a robot forward at the edge of the world.
 * Ensures that a robot cannot move outside the world boundaries.
 */
public class MoveForwardEdgeAcceptanceTest {

    private World world;
    private Robot testRobot;
    private ServerCommandHandler handler;

    @BeforeEach
    void setUp() throws Exception {
        // Set configuration for a 1x1 world
        setConfigField("HEIGHT", 1);
        setConfigField("WIDTH", 1);
        setConfigField("OBSTACLE_MODE", "none");

        // Initialize world
        world = new World(false);

        // Set an empty Maze
        Maze testMaze = new Maze("none");
        setWorldField("maze", testMaze);
        setWorldField("obstacleList", testMaze.getObstacles());

        // Add robot at (0,0)
        testRobot = new Robot("HAL", "hitbot");
        testRobot.setPosition(new Position(0, 0));
        testRobot.setCurrentDirection(Direction.NORTH);
        world.addRobot(testRobot);
        world.setCurrentRobot(testRobot);

        // Initialize ServerCommandHandler with null DB manager
        handler = new ServerCommandHandler(world, null);
    }

    /**
     * Test that a robot at the edge of the world cannot move beyond boundaries.
     */
    @Test
    @DisplayName("AT-9.1.1: Test moving at the edge of the world")
    void testMoveForwardAtEdgeOfWorld() {
        // Create command
        JsonObject command = new JsonObject();
        command.addProperty("command", "forward");
        command.addProperty("robot", "HAL");
        command.addProperty("steps", 5);

        // Execute command
        JsonObject response = handler.handleCommand(command, world);

        // Extract data
        JsonObject data = response.getAsJsonObject("data");

        // Assertions
        assertEquals(0, data.get("x").getAsInt(), "Robot should not change x-coordinate");
        assertEquals(0, data.get("y").getAsInt(), "Robot should stay at y=0");
        assertEquals("At the NORTH edge", data.get("message").getAsString(), "Message should indicate edge");

        // Verify robot position in world
        assertEquals(new Position(0, 0), testRobot.getPosition(), "Robot position should remain (0,0)");
    }

    // === Utilities ===

    private void setConfigField(String fieldName, Object value) throws Exception {
        Field field = Config.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(null, value);
    }

    private void setWorldField(String fieldName, Object value) throws Exception {
        Field field = World.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(world, value);
    }
}
