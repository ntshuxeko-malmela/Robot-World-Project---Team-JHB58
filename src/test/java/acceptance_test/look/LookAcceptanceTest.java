package acceptance_test.look;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.Position;
import za.co.wethinkcode.robots.config.Config;
import za.co.wethinkcode.robots.maze.Maze;
import za.co.wethinkcode.robots.obstacle.Obstacle;
import za.co.wethinkcode.robots.obstacle.ObstacleType;
import za.co.wethinkcode.robots.robot.Robot;
import za.co.wethinkcode.robots.world.World;
import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

public class LookAcceptanceTest {
    private World world;
    private Robot testRobot;

    @BeforeEach
    void setUp() throws Exception {
        setConfigField("HEIGHT", 2);
        setConfigField("WIDTH", 2);
        setConfigField("OBSTACLE_MODE", "none");

        world = new World(false);
        Maze testMaze = new Maze("none");
        setField(world, "maze", testMaze);
        setField(world, "obstacleList", testMaze.getObstacles());

        testRobot = createTestRobot("HAL", new Position(0, 0));
        world.addRobot(testRobot);
        world.setCurrentRobot(testRobot);

        Robot otherRobot = createTestRobot("BOSS", new Position(1, 0));
        world.addRobot(otherRobot);

        world.getObstacles().add(new Obstacle(0, 1, 0, 1, ObstacleType.MOUNTAIN));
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
        Robot robot = new Robot(name, "soldier");
        robot.setPosition(position);
        return robot;
    }

    @Test
    @DisplayName("AT-11.1: Look detects obstacles and robots")
    void testLookDetectsObstacleAndRobot() {
        JSONObject command = new JSONObject()
                .put("command", "look")
                .put("robot", "HAL");

        String response = world.handleCommand(command.toString());
        System.out.println("Look Response: " + response);

        JSONObject result = new JSONObject(response);
        assertEquals("OK", result.getString("result"), "Response should be OK");
        JSONArray objects = result.getJSONObject("data").getJSONArray("objects");
        boolean foundObstacle = false;
        boolean foundRobot = false;

        for (int i = 0; i < objects.length(); i++) {
            JSONObject obj = objects.getJSONObject(i);
            String type = obj.getString("type");
            int distance = obj.getInt("distance");

            if ("obstacle".equalsIgnoreCase(type) && distance == 1) {
                foundObstacle = true;
            }
            if ("robot".equalsIgnoreCase(type) && distance == 1) {
                foundRobot = true;
            }
        }

        assertTrue(foundObstacle, "Obstacle should be detected at distance 1");
        assertTrue(foundRobot, "Another robot should be detected at distance 1");
    }
}
