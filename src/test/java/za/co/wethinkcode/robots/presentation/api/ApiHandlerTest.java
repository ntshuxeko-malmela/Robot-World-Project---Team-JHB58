package za.co.wethinkcode.robots.presentation.api;

import com.google.gson.JsonObject;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import za.co.wethinkcode.robots.domain.model.Direction;
import za.co.wethinkcode.robots.domain.model.OperationalStatus;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.domain.world.IWorldDataAccess;
import za.co.wethinkcode.robots.presentation.server.console.MultiServers;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the ApiHandler class.
 * <p>
 * These tests verify the REST API behavior for world management and robot operations.
 * The tests are updated to work without the deprecated handleCommandAndGetResponse() method.
 * </p>
 */
public class ApiHandlerTest {

    private Context context;            // Mocked HTTP context for API calls
    private IWorldDataAccess mockDatabase; // Mocked database for persistence operations

    /**
     * Sets up mocks before each test.
     * Initializes Context and IWorldDataAccess mocks and injects the database into ApiHandler.
     */
    @BeforeEach
    public void setUp() {
        context = mock(Context.class);
        mockDatabase = mock(IWorldDataAccess.class);
        ApiHandler.setDatabase(mockDatabase);

        // Ensure fluent API calls on the mocked context
        when(context.status(any(HttpStatus.class))).thenReturn(context);
        when(context.json(any())).thenReturn(context);
    }

    // ----------------------------------- GET Current World -----------------------------------

    /**
     * Test the scenario where no active world exists.
     * The API should return 404 NOT_FOUND with an error message.
     */
    @Test
    public void testGetCurrentWorld_NoWorldFound() {
        when(mockDatabase.getCurrentWorld()).thenReturn(null);

        ApiHandler.getCurrentWorld(context);

        verify(context).status(HttpStatus.NOT_FOUND);

        // Capture the JSON response
        ArgumentCaptor<JsonObject> captor = ArgumentCaptor.forClass(JsonObject.class);
        verify(context).json(captor.capture());
        JsonObject response = captor.getValue();

        assertEquals("No active world found", response.get("error").getAsString());
    }

    /**
     * Test the scenario where an active world exists.
     * The API should return 200 OK with the world JSON.
     */
    @Test
    public void testGetCurrentWorld_Success() {
        JsonObject worldJson = new JsonObject();
        worldJson.addProperty("name", "testWorld");
        when(mockDatabase.getCurrentWorld()).thenReturn(worldJson);

        ApiHandler.getCurrentWorld(context);

        verify(context).status(HttpStatus.OK);
        verify(context).json(worldJson);
    }

    // ----------------------------------- GET World by Name -----------------------------------

    /**
     * Test the scenario where a world with the requested name does not exist.
     * The API should return 404 NOT_FOUND with an error message.
     */
    @Test
    public void testGetWorldByName_NoWorldFound() throws Exception {
        when(context.pathParam("world")).thenReturn("testWorld");
        when(mockDatabase.getWorldByName("testWorld")).thenReturn(null);

        ApiHandler.getWorldByName(context);

        verify(context).status(HttpStatus.NOT_FOUND);
        ArgumentCaptor<JsonObject> captor = ArgumentCaptor.forClass(JsonObject.class);
        verify(context).json(captor.capture());

        JsonObject response = captor.getValue();
        assertEquals("World testWorld not found", response.get("error").getAsString());
    }

    /**
     * Test the scenario where a world with the requested name exists.
     * The API should return 200 OK with the world JSON.
     */
    @Test
    public void testGetWorldByName_Success() throws Exception {
        when(context.pathParam("world")).thenReturn("testWorld");
        JsonObject worldJson = new JsonObject();
        worldJson.addProperty("name", "testWorld");
        when(mockDatabase.getWorldByName("testWorld")).thenReturn(worldJson);

        ApiHandler.getWorldByName(context);

        verify(context).status(HttpStatus.OK);
        verify(context).json(worldJson);
    }

    // ----------------------------------- Launch Robot -----------------------------------

    /**
     * Test launching a robot with a name that already exists in the world.
     * The API should return 409 CONFLICT with an error message.
     */
    @Test
    public void testLaunchRobot_RobotNameConflict() {
        // Arrange
        when(context.pathParam("name")).thenReturn("robot1");
        when(context.body()).thenReturn("{\"name\":\"robot1\"}");

        World mockWorld = new World(false);
        mockWorld.addRobot(new Robot("robot1", "hitbot")); // Add existing robot

        // Inject the world into the server
        when(MultiServers.getServer().getWorld()).thenReturn(mockWorld);

        // Act
        ApiHandler.launchRobot(context);

        // Assert
        verify(context).status(HttpStatus.CONFLICT);
        ArgumentCaptor<JsonObject> captor = ArgumentCaptor.forClass(JsonObject.class);
        verify(context).json(captor.capture());
        JsonObject response = captor.getValue();

        assertEquals("ERROR", response.get("result").getAsString());
        assertEquals("Robot name 'robot1' is already taken",
                response.getAsJsonObject("data").get("message").getAsString());
    }

    /**
     * Test launching a new robot successfully.
     * The API should return 200 OK with a success message, and the robot should exist in the world.
     */
    @Test
    public void testLaunchRobot_Success() {
        when(context.pathParam("name")).thenReturn("robot1");
        when(context.body()).thenReturn("{\"name\":\"robot1\"}");

        World mockWorld = new World(false);
        when(MultiServers.getServer().getWorld()).thenReturn(mockWorld);

        ApiHandler.launchRobot(context);

        verify(context).status(HttpStatus.OK);
        ArgumentCaptor<JsonObject> captor = ArgumentCaptor.forClass(JsonObject.class);
        verify(context).json(captor.capture());
        JsonObject response = captor.getValue();

        assertEquals("OK", response.get("result").getAsString());
        assertEquals("Robot 'robot1' launched successfully.",
                response.getAsJsonObject("data").get("message").getAsString());

        // Ensure the robot exists in the world with correct properties
        List<Robot> robots = mockWorld.getRobots();
        assertEquals(1, robots.size());
        assertEquals("robot1", robots.get(0).getName());
        assertEquals("hitbot", robots.get(0).getType());
        assertEquals(OperationalStatus.NORMAL, robots.get(0).getStatus());
    }

    /**
     * Test launching a robot when there is no active world.
     * The API should return 503 SERVICE_UNAVAILABLE with an error message.
     */
    @Test
    public void testLaunchRobot_NoWorld() {
        when(context.pathParam("name")).thenReturn("robot1");
        when(context.body()).thenReturn("{\"name\":\"robot1\"}");
        when(mockDatabase.getCurrentWorld()).thenReturn(null);

        ApiHandler.launchRobot(context);

        verify(context).status(HttpStatus.SERVICE_UNAVAILABLE);
        ArgumentCaptor<JsonObject> captor = ArgumentCaptor.forClass(JsonObject.class);
        verify(context).json(captor.capture());
        JsonObject response = captor.getValue();

        assertEquals("ERROR", response.get("result").getAsString());
        assertEquals("No active world available",
                response.getAsJsonObject("data").get("message").getAsString());
    }
}
