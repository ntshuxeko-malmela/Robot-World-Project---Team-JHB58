package za.co.wethinkcode.robots.command;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.application.Commands.robot.StateCommand;
import za.co.wethinkcode.robots.domain.model.Direction;
import za.co.wethinkcode.robots.domain.model.OperationalStatus;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link StateCommand}.
 * Ensures the command properly reports the robot state or returns an error when inactive.
 */
public class StateCommandTest {

    private World mockWorld;
    private Robot mockRobot;
    private Command stateCommand;

    /** Set up test environment before each test. */
    @BeforeEach
    void setUp() {
        mockWorld = mock(World.class);
        mockRobot = mock(Robot.class);
        stateCommand = StateCommand.getInstance();
    }

    /**
     * Tests that when a robot is active in the world, the command returns
     * a valid "OK" result and includes detailed robot state information.
     */
    @Test
    @DisplayName("execute() should return OK with valid robot state when a robot exists")
    void execute_currentRobotExists_returnsOkResponse() {
        when(mockWorld.getCurrentRobot()).thenReturn(mockRobot);

        // Mock robot details to match Robot.state() format
        when(mockRobot.state()).thenReturn(new Robot("HAL", "soldier").state());

        JsonObject response = stateCommand.execute(mockWorld);

        // Validate response structure
        assertNotNull(response);
        assertEquals("OK", response.get("result").getAsString());
        assertTrue(response.has("data"));
        assertTrue(response.has("state"));

        // Verify "data" message
        JsonObject data = response.getAsJsonObject("data");
        assertEquals("Current robot state", data.get("message").getAsString());

        // Verify "state" object structure
        JsonObject state = response.getAsJsonObject("state");
        assertTrue(state.has("position"));
        assertTrue(state.has("direction"));
        assertTrue(state.has("shields"));
        assertTrue(state.has("shots"));
        assertTrue(state.has("status"));
    }

    /**
     * Tests that when there is no active robot, an error response is returned.
     */
    @Test
    @DisplayName("execute() should return ERROR when no current robot exists")
    void execute_noCurrentRobot_returnsErrorResponse() {
        when(mockWorld.getCurrentRobot()).thenReturn(null);

        JsonObject response = stateCommand.execute(mockWorld);

        assertNotNull(response);
        assertEquals("ERROR", response.get("result").getAsString());
        JsonObject data = response.getAsJsonObject("data");
        assertEquals("No active robot. Cannot get state.", data.get("message").getAsString());
        assertFalse(response.has("state"));
    }

    /** Tests that getName() returns "state". */
    @Test
    @DisplayName("getName() should return 'state'")
    void getName_returnsCorrectCommandName() {
        assertEquals("state", stateCommand.getName());
    }

    /** Tests that getArgument() returns null (no arguments). */
    @Test
    @DisplayName("getArgument() should return null")
    void getArgument_returnsNull() {
        assertNull(stateCommand.getArgument());
    }

    /** Tests that getArguments() returns null (no argument array). */
    @Test
    @DisplayName("getArguments() should return null")
    void getArguments_returnsNull() {
        assertNull(stateCommand.getArguments());
    }

    /** Verifies singleton behavior of getInstance(). */
    @Test
    @DisplayName("getInstance() should return the same instance")
    void getInstance_returnsSingletonInstance() {
        Command instance1 = StateCommand.getInstance();
        Command instance2 = StateCommand.getInstance();
        assertSame(instance1, instance2);
    }
}
