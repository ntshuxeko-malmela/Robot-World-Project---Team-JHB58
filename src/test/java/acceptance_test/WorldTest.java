package acceptance_test;

import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import za.co.wethinkcode.robots.maze.Maze;
import za.co.wethinkcode.robots.obstacle.Obstacle;
import za.co.wethinkcode.robots.robot.Robot;
import za.co.wethinkcode.robots.world.World;
import za.co.wethinkcode.robots.world.WorldGUI;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.when;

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
}
