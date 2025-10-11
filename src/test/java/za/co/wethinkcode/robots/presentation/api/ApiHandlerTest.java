package za.co.wethinkcode.robots.presentation.api;

import com.google.gson.JsonObject;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import za.co.wethinkcode.robots.domain.model.Direction;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.IWorldDataAccess;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.presentation.server.console.MultiServers;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class ApiHandlerTest {
    private Context context;
    private IWorldDataAccess mockDatabase;

    @BeforeEach
    public void setUp() {
        context = mock(Context.class);
        mockDatabase = mock(IWorldDataAccess.class);
        // Inject the mock database to override static initialization
        ApiHandler.setDatabase(mockDatabase);
        // Allow method chaining for status() and json()
        when(context.status(any(HttpStatus.class))).thenReturn(context);
        when(context.json(any())).thenReturn(context);
    }

    @Test
    public void testGetCurrentWorld_NoWorldFound() {
        // Simulate database returning null
        when(mockDatabase.getCurrentWorld()).thenReturn(null);
        ApiHandler.getCurrentWorld(context);
        verify(context).status(HttpStatus.NOT_FOUND);
        ArgumentCaptor<JsonObject> captor = ArgumentCaptor.forClass(JsonObject.class);
        verify(context).json(captor.capture());
        JsonObject response = captor.getValue();
        assertEquals("No active world found", response.get("error").getAsString());
    }

    @Test
    public void testGetCurrentWorld_Success() {
        // Simulate database returning a valid world
        JsonObject worldJson = new JsonObject();
        worldJson.addProperty("name", "testWorld");
        when(mockDatabase.getCurrentWorld()).thenReturn(worldJson);
        ApiHandler.getCurrentWorld(context);
        verify(context).status(HttpStatus.OK);
        verify(context).json(eq(worldJson));
    }

    @Test
    public void testGetWorldByName_NoWorldFound() {
        when(context.pathParam("world")).thenReturn("testWorld");
        try {
            when(mockDatabase.getWorldByName("testWorld")).thenReturn(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        ApiHandler.getWorldByName(context);
        verify(context).status(HttpStatus.NOT_FOUND);
        ArgumentCaptor<JsonObject> captor = ArgumentCaptor.forClass(JsonObject.class);
        verify(context).json(captor.capture());
        JsonObject response = captor.getValue();
        assertEquals("World testWorld not found", response.get("error").getAsString());
    }

    @Test
    public void testGetWorldByName_Success() {
        when(context.pathParam("world")).thenReturn("testWorld");
        JsonObject worldJson = new JsonObject();
        worldJson.addProperty("name", "testWorld");
        try {
            when(mockDatabase.getWorldByName("testWorld")).thenReturn(worldJson);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        ApiHandler.getWorldByName(context);
        verify(context).status(HttpStatus.OK);
        verify(context).json(eq(worldJson));
    }

    @Test
    public void testLaunchRobot_RobotNameConflict() {
        when(context.pathParam("name")).thenReturn("robot1");
        when(context.body()).thenReturn("{\"name\":\"robot1\"}");
        // Mock World instance to simulate robot name conflict
        World mockWorld = mock(World.class);
        when(mockWorld.handleCommandAndGetResponse(anyString())).thenReturn(new JsonObject());
        when(MultiServers.getServer().getWorld()).thenReturn(mockWorld);
        when(mockWorld.getRobots()).thenReturn(List.of(new Robot("robot1", Direction.NORTH)));
        ApiHandler.launchRobot(context);
        verify(context).status(HttpStatus.CONFLICT);
        ArgumentCaptor<JsonObject> captor = ArgumentCaptor.forClass(JsonObject.class);
        verify(context).json(captor.capture());
        JsonObject response = captor.getValue();
        assertEquals("ERROR", response.get("result").getAsString());
        assertEquals("Robot name 'robot1' is already taken", response.get("data").getAsJsonObject().get("message").getAsString());
    }

    @Test
    public void testLaunchRobot_Success() {
        when(context.pathParam("name")).thenReturn("robot1");
        when(context.body()).thenReturn("{\"name\":\"robot1\"}");
        // Mock World instance for successful launch
        World mockWorld = mock(World.class);
        JsonObject successResponse = new JsonObject();
        successResponse.addProperty("result", "OK");
        when(mockWorld.handleCommandAndGetResponse(anyString())).thenReturn(successResponse);
        when(MultiServers.getServer().getWorld()).thenReturn(mockWorld);
        when(mockWorld.getRobots()).thenReturn(List.of()); // No existing robots
        ApiHandler.launchRobot(context);
        verify(context).status(HttpStatus.OK);
        verify(context).json(eq(successResponse));
    }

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
        assertEquals("No active world available", response.get("data").getAsJsonObject().get("message").getAsString());
    }
}