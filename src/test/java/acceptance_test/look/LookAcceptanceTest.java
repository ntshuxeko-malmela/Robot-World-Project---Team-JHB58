package acceptance_test.look;

import com.google.gson.JsonObject;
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
import za.co.wethinkcode.robots.domain.model.Direction;
import com.google.gson.JsonArray;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

public class LookAcceptanceTest {
    private World world;
    private Robot testRobot;
    private ServerCommandHandler handler;

    @BeforeEach
    void setUp() throws Exception {
        // Set world config to 2x2 with no obstacles from config file
        setConfigField("HEIGHT", 2);
        setConfigField("WIDTH", 2);
        setConfigField("OBSTACLE_MODE", "none");

        // Create world and maze with no obstacles initially
        world = new World(false);
        Maze testMaze = new Maze("none");

        // Inject maze and obstacles list via reflection to the world
        setField(world, "maze", testMaze);
        setField(world, "obstacleList", testMaze.getObstacles());

        // Create test robot HAL at (0,0), facing NORTH by default
        testRobot = createTestRobot("HAL", new Position(0, 0));
        testRobot.setCurrentDirection(Direction.NORTH);
        world.addRobot(testRobot);
        world.setCurrentRobot(testRobot);

        // Add another robot BOSS at (1,0)
        Robot otherRobot = createTestRobot("BOSS", new Position(1, 0));
        world.addRobot(otherRobot);

        // Add mountain obstacle at (0,1)
        world.getObstacleList().add(new Obstacle(0, 1, 0, 1, ObstacleType.MOUNTAIN));

        // Initialize server command handler with a dummy WorldDatabaseManager
        handler = new ServerCommandHandler(world, new WorldDatabaseManager("robotWorldsTestPU"));
    }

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

    @Test
    @DisplayName("AT-11.1a: Look detects mountain obstacle to the NORTH")
    void testLookDetectsMountainObstacleNorth() {
        // HAL is facing NORTH, mountain at (0,1)
        JsonObject command = new JsonObject();
        command.addProperty("command", "look");
        command.addProperty("robot", "HAL");

        JsonObject response = handler.handleCommand(command, world);
        System.out.println("Look NORTH Response: " + response);

        assertEquals("OK", response.get("result").getAsString(), "Response should be OK");

        JsonArray objects = response.getAsJsonObject("data").getAsJsonArray("objects");
        assertEquals(1, objects.size(), "Should detect exactly one object");

        JsonObject obj = objects.get(0).getAsJsonObject();
        assertEquals("mountain", obj.get("type").getAsString(), "Detected object should be a mountain");
        assertEquals(1, obj.get("distance").getAsInt(), "Mountain should be at distance 1");
    }

    @Test
    @DisplayName("AT-11.1b: Look detects robot to the EAST")
    void testLookDetectsRobotEast() {
        testRobot.setCurrentDirection(Direction.EAST);

        JsonObject command = new JsonObject();
        command.addProperty("command", "look");
        command.addProperty("robot", "HAL");

        JsonObject response = handler.handleCommand(command, world);
        System.out.println("Look EAST Response: " + response);

        assertEquals("OK", response.get("result").getAsString(), "Response should be OK");

        JsonArray objects = response.getAsJsonObject("data").getAsJsonArray("objects");
        assertEquals(1, objects.size(), "Should detect exactly one object");

        JsonObject obj = objects.get(0).getAsJsonObject();
        assertEquals("robot", obj.get("type").getAsString(), "Detected object should be a robot");
        assertEquals(1, obj.get("distance").getAsInt(), "Robot should be at distance 1");
    }

    @Test
    @DisplayName("AT-11.1c: Look detects nothing to the SOUTH")
    void testLookDetectsNothingSouth() {
        testRobot.setCurrentDirection(Direction.SOUTH);

        JsonObject command = new JsonObject();
        command.addProperty("command", "look");
        command.addProperty("robot", "HAL");

        JsonObject response = handler.handleCommand(command, world);
        System.out.println("Look SOUTH Response: " + response);

        assertEquals("OK", response.get("result").getAsString(), "Response should be OK");

        JsonArray objects = response.getAsJsonObject("data").getAsJsonArray("objects");
        assertEquals(0, objects.size(), "Should detect no objects to the SOUTH");
    }

    @Test
    @DisplayName("AT-11.1d: Look detects nothing to the WEST")
    void testLookDetectsNothingWest() {
        testRobot.setCurrentDirection(Direction.WEST);

        JsonObject command = new JsonObject();
        command.addProperty("command", "look");
        command.addProperty("robot", "HAL");

        JsonObject response = handler.handleCommand(command, world);
        System.out.println("Look WEST Response: " + response);

        assertEquals("OK", response.get("result").getAsString(), "Response should be OK");

        JsonArray objects = response.getAsJsonObject("data").getAsJsonArray("objects");
        assertEquals(0, objects.size(), "Should detect no objects to the WEST");
    }
}
