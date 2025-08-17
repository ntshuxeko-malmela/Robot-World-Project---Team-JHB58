package za.co.wethinkcode.robots.presentation.api;

import com.google.gson.JsonObject;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import za.co.wethinkcode.robots.domain.world.IWorldDataAccess;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class ApiHandlerTest {
    private Context context;

    @BeforeEach
    public void setUp() {
        context = mock(Context.class);
        // Inject a mock database to prevent static initialization errors
        ApiHandler.setDatabase(mock(IWorldDataAccess.class));
        // Allow method chaining for status()
        when(context.status(any(HttpStatus.class))).thenReturn(context);
    }

    @Test
    public void testGetCurrentWorld_NoWorldFound() {
        // Simulate database returning null
        ApiHandler.getCurrentWorld(context);
        verify(context).status(HttpStatus.NOT_FOUND);
        verify(context).json(any());
    }

    @Test
    public void testGetWorldByName_NoWorldFound() {
        when(context.pathParam("world")).thenReturn("testWorld");
        ApiHandler.getWorldByName(context);
        verify(context).status(HttpStatus.NOT_FOUND);
        verify(context).json(any());
    }

    @Test
    public void testLaunchRobot_RobotNameConflict() {
        when(context.pathParam("name")).thenReturn("robot1");
        when(context.body()).thenReturn("{\"name\":\"robot1\"}");
        ApiHandler.launchRobot(context);
        verify(context, atLeastOnce()).status(any(HttpStatus.class));
        verify(context, atLeastOnce()).json(any());
    }
}
