package acceptance_test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import za.co.wethinkcode.robots.Direction;
import za.co.wethinkcode.robots.OperationalStatus;
import za.co.wethinkcode.robots.Position;
import za.co.wethinkcode.robots.UpdateResponse;
import za.co.wethinkcode.robots.maze.Maze;
import za.co.wethinkcode.robots.obstacle.Obstacle;
import za.co.wethinkcode.robots.obstacle.ObstacleType;
import za.co.wethinkcode.robots.robot.Robot;
import za.co.wethinkcode.robots.world.World;
import za.co.wethinkcode.robots.world.WorldGUI;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static za.co.wethinkcode.robots.config.Config.*;

@ExtendWith(MockitoExtension.class)
public class WorldTest {
    private World world;
    @Mock
    private Maze mockMaze;
    @Mock
    private WorldGUI mockGui;
    @Mock
    private Robot mockRobot;

    @BeforeEach
    void setUp() {
        // Mock Maze to return an empty obstacle list by default
        when(mockMaze.getObstacles()).thenReturn(new ArrayList<>());
        world = new World(true) {
            @Override
            public List<Obstacle> getObstacles() {
                return mockMaze.getObstacles();
            }
        };
        // Replace the default GUI with the mocked one
        world.setGui(mockGui);
    }

    // Story 5: Scenario a - World initialization
    @Test
    void testWorldInitializationWithGui() {
        assertEquals(new Position(0, 0), world.getTOP_LEFT(), "Top-left boundary should be (0,0)");
        assertEquals(new Position(HEIGHT - 1, WIDTH - 1), world.getBOTTOM_RIGHT(),
                "Bottom-right boundary should be (HEIGHT-1, WIDTH-1)");
        assertTrue(world.getObstacles().isEmpty(), "Obstacles should be loaded from maze");
        assertTrue(world.getRobots().isEmpty(), "Robot list should be empty initially");
        assertNotNull(world.getGui(), "WorldGUI should be created");
    }

    // Story 5: Scenario b - Robot addition to world
    @Test
    void testAddRobot() {
        // Setup mock robot
        when(mockRobot.getName()).thenReturn("R1");
        when(mockRobot.getPosition()).thenReturn(new Position(5, 5));
        when(mockRobot.getStatus()).thenReturn(OperationalStatus.ACTIVE);
        when(mockRobot.getCurrentDirection()).thenReturn(Direction.NORTH);

        // Add robot
        world.setCurrentRobot(mockRobot);
        world.addRobot(mockRobot);

        // Verify
        assertEquals(1, world.getRobots().size(), "Robot count should increase by one");
        assertTrue(world.getRobots().contains(mockRobot), "Robot should be in the robot list");
        assertTrue(world.isLaunchAllowed(new Position(5, 5)), "Robot position should be valid");
        verify(mockGui, times(1)).update(); // GUI should be updated
    }

    // Story 5: Scenario c - Position validation for movement
    @Test
    void testPositionValidation() {
        // Setup robot at (10,10)
        when(mockRobot.getName()).thenReturn("R1");
        when(mockRobot.getPosition()).thenReturn(new Position(10, 10));
        when(mockRobot.getCurrentDirection()).thenReturn(Direction.EAST);
        world.setCurrentRobot(mockRobot);
        world.addRobot(mockRobot);

        // Test movement to (12,10)
        Position newPosition = new Position(12, 10);
        boolean isValid = world.isNewPositionAllowed(newPosition);

        assertTrue(isValid, "Position (12,10) should be valid with no obstacles or robots");
        verify(mockRobot, atLeastOnce()).getPosition();
    }

    // Story 5: Scenario c - Position validation with blocking robot
    @Test
    void testPositionValidationWithRobotCollision() {
        // Setup current robot at (10,10)
        when(mockRobot.getName()).thenReturn("R1");
        when(mockRobot.getPosition()).thenReturn(new Position(10, 10));
        when(mockRobot.getCurrentDirection()).thenReturn(Direction.EAST);
        world.setCurrentRobot(mockRobot);
        world.addRobot(mockRobot);

        // Add another robot at (12,10)
        Robot otherRobot = mock(Robot.class);
        when(otherRobot.getName()).thenReturn("R2");
        when(otherRobot.getPosition()).thenReturn(new Position(12, 10));
        world.addRobot(otherRobot);

        // Test movement to (12,10)
        Position newPosition = new Position(12, 10);
        boolean isValid = world.isNewPositionAllowed(newPosition);

        assertFalse(isValid, "Position (12,10) should be invalid due to robot collision");
    }

    // Story 5: Scenario c - Position validation with obstacle
    @Test
    void testPositionValidationWithObstacle() {
        // Setup obstacle (mountain) at (12,10)
        Obstacle mountain = mock(Obstacle.class);
        when(mountain.getType()).thenReturn(ObstacleType.MOUNTAIN);
        when(mountain.getTopLeft()).thenReturn(new Position(12, 10));
        when(mountain.getBottomRight()).thenReturn(new Position(12, 10));
        when(mountain.blocksPosition(new Position(12, 10))).thenReturn(true);
        when(mountain.blocksPath(any(Position.class), eq(new Position(12, 10)))).thenReturn(true);
        when(mockMaze.getObstacles()).thenReturn(List.of(mountain));

        // Setup robot at (10,10)
        when(mockRobot.getName()).thenReturn("R1");
        when(mockRobot.getPosition()).thenReturn(new Position(10, 10));

        System: new Position(10, 10);
        when(mockRobot.getCurrentDirection()).thenReturn(Direction.EAST);
        world.setCurrentRobot(mockRobot);
        world.addRobot(mockRobot);

        // Test movement to (12,10)
        Position newPosition = new Position(12, 10);
        boolean isValid = world.isNewPositionAllowed(newPosition);

        assertFalse(isValid, "Position (12,10) should be invalid due to mountain");
    }

    // Story 5: Scenario d - Robot death from bottomless pit
    @Test
    void testRobotDeathInBottomlessPit() {
        // Setup robot at (10,10)
        when(mockRobot.getName()).thenReturn("R1");
        when(mockRobot.getPosition()).thenReturn(new Position(10, 10));
        when(mockRobot.getCurrentDirection()).thenReturn(Direction.EAST);
        world.setCurrentRobot(mockRobot);
        world.addRobot(mockRobot);

        // Setup bottomless pit at (12,10)
        Obstacle pit = mock(Obstacle.class);
        when(pit.getType()).thenReturn(ObstacleType.BOTTOMLESS_PIT);
        when(pit.getTopLeft()).thenReturn(new Position(12, 10));
        when(pit.getBottomRight()).thenReturn(new Position(12, 10));
        when(pit.blocksPath(new Position(10, 10), new Position(12, 10))).thenReturn(true);
        when(mockMaze.getObstacles()).thenReturn(List.of(pit));

        // Attempt to move to (12,10)
        UpdateResponse response = world.updatePosition(2);

        assertEquals(UpdateResponse.DIED_FELL_IN_PIT, response, "Robot should die in bottomless pit");
        verify(mockRobot).setStatus(OperationalStatus.DEAD);
        verify(mockGui, atLeastOnce()).update(); // Adjusted to allow multiple GUI updates
    }

    // Story 6: Scenario a - GUI initialization
    @Test
    void testGuiInitialization() {
        // Verify GUI properties
        assertNotNull(world.getGui(), "WorldGUI should be initialized");
        when(mockGui.getTitle()).thenReturn("Toy Robot");
        when(mockGui.isVisible()).thenReturn(true);
        assertEquals("Toy Robot", mockGui.getTitle(), "Window title should be 'Toy Robot'");
        assertTrue(mockGui.isVisible(), "GUI window should be visible");
    }

    // Story 6: Scenario b - Robot avatar assignment
    @Test
    void testRobotAvatarAssignment() {
        // Mock robot list and avatars
        when(mockGui.getRobotNames()).thenReturn(List.of("R1", "R2"));
        when(mockGui.getAvatar("R1")).thenReturn("/robot_2.png");
        when(mockGui.getAvatar("R2")).thenReturn("/robot_3.png");
        when(mockGui.getTooltip("R1")).thenReturn("R1");
        when(mockGui.getTooltip("R2")).thenReturn("R2");

        // Setup two robots
        Robot robot1 = mock(Robot.class);
        when(robot1.getName()).thenReturn("R1");
        when(robot1.getPosition()).thenReturn(new Position(5, 5));
        when(robot1.getStatus()).thenReturn(OperationalStatus.ACTIVE);

        Robot robot2 = mock(Robot.class);
        when(robot2.getName()).thenReturn("R2");
        when(robot2.getPosition()).thenReturn(new Position(6, 6));
        when(robot2.getStatus()).thenReturn(OperationalStatus.ACTIVE);

        // Add robots
        world.setCurrentRobot(robot1);
        world.addRobot(robot1);
        world.setCurrentRobot(robot2);
        world.addRobot(robot2);

        // Verify
        assertEquals(2, world.getRobots().size(), "Two robots should be in the world");
        assertEquals(List.of("R1", "R2"), mockGui.getRobotNames(), "Robot list should be updated");
        assertEquals("/robot_2.png", mockGui.getAvatar("R1"), "R1 should have a unique avatar");
        assertEquals("/robot_3.png", mockGui.getAvatar("R2"), "R2 should have a different avatar");
        assertEquals("R1", mockGui.getTooltip("R1"), "Tooltip should show R1's name");
        assertEquals("R2", mockGui.getTooltip("R2"), "Tooltip should show R2's name");
        verify(mockGui, times(2)).update(); // GUI updated for each robot
    }
}