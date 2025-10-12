package acceptance_test.look;

import com.google.gson.JsonObject;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.infrastructure.config.Config;
import za.co.wethinkcode.robots.domain.maze.Maze;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.presentation.server.ServerCommandHandler;
import za.co.wethinkcode.robots.infrastructure.persistence.WorldDatabaseManager;

import java.lang.reflect.Field;
import java.util.List;

import static javax.swing.UIManager.put;
import static org.junit.jupiter.api.Assertions.*;
import static za.co.wethinkcode.robots.domain.model.Direction.NORTH;

/**
 * Acceptance test for the "look" command, verifying detection of obstacles and robots.
 * <p>
 * This test ensures that the robot can detect both obstacles and other robots at a specified distance
 * and that the response format is correct.
 * </p>
 */
public class LookDetectRobotsAndObstacleTest {

    private World world;
    private Robot hal;

    /**
     * Sets up a 2x2 world with no obstacles except one mountain at (0,1),
     * launches HAL at (0,0) facing NORTH, and adds multiple other robots at (0,1).
     */
    @BeforeEach
    void setUp() throws Exception {
        // Configure world dimensions
        setConfig("HEIGHT", 2);
        setConfig("WIDTH", 2);
        setConfig("OBSTACLE_MODE", "none");

        // Create a clean world
        world = new World(false);
        Maze emptyMaze = new Maze("none");

        // Inject maze and obstacle list
        setField(world, "maze", emptyMaze);
        setField(world, "obstacleList", emptyMaze.getObstacles());

        // Launch HAL at (0,0)
        hal = new Robot("HAL", "hitbot");
        hal.setPosition(new Position(0, 0));
        hal.setCurrentDirection(NORTH);
        world.addRobot(hal);
        world.setCurrentRobot(hal);

        // Add mountain at (0,1)
        world.getObstacleList().add(new Obstacle(0, 1, 0, 1, ObstacleType.MOUNTAIN));

        // Add 7 other robots at (0,1)
        List<String> robotNames = List.of("R2D2", "BOSS", "OPTIMUS", "WALL-E", "MEGA", "EVA", "SAM");
        for (String name : robotNames) {
            Robot bot = new Robot(name, "hitbot");
            bot.setPosition(new Position(0, 1));
            world.addRobot(bot);
        }
    }

    /**
     * Tests that the "look" command correctly detects one obstacle and multiple robots at distance 1.
     */
    @Test
    @DisplayName("AT-11.1.2: Look detects 1 obstacle and 3 robots at distance 1")
    void testLookDetectsObstacleAndRobotsAtSameDistance() {
        JsonObject command = new JsonObject();
        command.addProperty("command", "look");
        command.addProperty("robot", "HAL");

        // Use handleCommandAndGetResponse helper method
        String response = handleCommandAndGetResponse(command);
        System.out.println("Look Response: " + response);

        JSONObject result = new JSONObject(response);
        assertEquals("OK", result.getString("result"), "Response should be OK");

        JSONArray objects = result.getJSONObject("data").getJSONArray("objects");

        int obstacleCount = 0;
        int robotCount = 0;

        for (int i = 0; i < objects.length(); i++) {
            JSONObject obj = objects.getJSONObject(i);
            assertEquals(1, obj.getInt("distance"), "All objects should be at distance 1");
            if (obj.getString("type").equals("mountain")) obstacleCount++;
            if (obj.getString("type").equals("robot")) robotCount++;
        }

        assertTrue(obstacleCount >= 1, "Should detect at least one obstacle");
        assertTrue(robotCount >= 3, "Should detect at least three robots");
    }

    // === Utilities ===

    /**
     * Sends a JSON command to the world using a temporary ServerCommandHandler.
     *
     * @param command JSON command to handle
     * @return String response from the command
     */
    private String handleCommandAndGetResponse(JsonObject command) {
        ServerCommandHandler handler = new ServerCommandHandler(world, new WorldDatabaseManager("RobotWorldPU"));
        return handler.handleCommand(command, world).toString();
    }

    /**
     * Sets a configuration field via reflection.
     *
     * @param fieldName Name of the field
     * @param value Value to set
     * @throws Exception Reflection errors
     */
    private void setConfig(String fieldName, Object value) throws Exception {
        Field field = Config.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(null, value);
    }

    /**
     * Sets a private field of the World object via reflection.
     *
     * @param target Target object (World)
     * @param fieldName Field name to set
     * @param value Value to inject
     * @throws Exception Reflection errors
     */
    private void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = World.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
