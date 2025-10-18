package acceptance_test.Moveforward;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.domain.model.Direction;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.domain.model.UpdateResponse;
import za.co.wethinkcode.robots.domain.model.OperationalStatus;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Acceptance tests for robot forward movement in the world.
 */
class RobotForwardCommandTest {

    private World world;
    private Robot robot;

    /**
     * Setup before each test: create a world and a robot.
     */
    @BeforeEach
    void setup() {
        // Create a 5x5 world for general tests
        world = new World(false);
        world.setName("TestWorld");

        // Robot at [2,2], facing NORTH
        robot = new Robot("HAL", Direction.NORTH, 2, 2);
        world.addRobot(robot);
    }

    /**
     * Test that moving the robot at the edge of the world kills it and returns FAILURE_OUT_OF_BOUNDS.
     */
    @Test
    @DisplayName("Moving at the edge of the world should kill the robot")
    void testMoveForwardAtEdge() {
        // Move robot to top edge
        robot.setPosition(new Position(0, 0));
        robot.setCurrentDirection(Direction.NORTH);

        // Try to move 5 steps NORTH
        UpdateResponse response = world.updatePosition(5);

        // Robot should stay at [0,0]
        Position pos = robot.getPosition();
        assertEquals(0, pos.getX());
        assertEquals(0, pos.getY());

        // Response should indicate out of bounds
        assertEquals(UpdateResponse.FAILURE_OUT_OF_BOUNDS, response);

        // Status should be DEAD
        assertEquals(OperationalStatus.DEAD, robot.getStatus());
    }

    /**
     * Test that moving in open space works correctly.
     */
    @Test
    @DisplayName("Robot moves correctly in open space")
    void testMoveForwardInOpenSpace() {
        // Move 2 steps NORTH
        robot.setPosition(new Position(2, 4));
        robot.setCurrentDirection(Direction.NORTH);

        UpdateResponse response = world.updatePosition(2);

        // Robot should move
        Position pos = robot.getPosition();
        assertEquals(2, pos.getX());
        assertEquals(2, pos.getY());

        // Response should indicate success
        assertEquals(UpdateResponse.SUCCESS, response);

        // Status should remain NORMAL
        assertEquals(OperationalStatus.NORMAL, robot.getStatus());
    }

    /**
     * Test that moving into an obstacle fails with FAILURE_OBSTRUCTED.
     */
    @Test
    @DisplayName("Moving into obstacle should fail")
    void testMoveForwardBlockedByObstacle() {
        // Place obstacle directly in front of robot
        // Robot at [2,2], facing NORTH, obstacle at [2,1]
        world.getObstacleList().clear();
        world.getObstacleList().add(new Obstacle(
                2, 1, 2, 1, ObstacleType.MOUNTAIN
        ));

        // Attempt to move 1 step NORTH into obstacle
        UpdateResponse response = world.updatePosition(1);

        // Robot should remain at [2,2]
        Position pos = robot.getPosition();
        assertEquals(2, pos.getX());
        assertEquals(2, pos.getY());

        // Response should indicate obstruction
        assertEquals(UpdateResponse.FAILURE_OBSTRUCTED, response);

        // Status should remain NORMAL
        assertEquals(OperationalStatus.NORMAL, robot.getStatus());
    }
}
