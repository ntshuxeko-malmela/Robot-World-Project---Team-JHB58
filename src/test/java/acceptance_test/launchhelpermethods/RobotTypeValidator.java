package acceptance_test.launchhelpermethods;

import com.google.gson.JsonObject;
import static org.junit.jupiter.api.Assertions.*;
import static acceptance_test.launchhelpermethods.LaunchTestConstants.*;

/**
 * Validator for robot types and properties
 */
public class RobotTypeValidator {



    /**
     * Validates robot creation response for specific type
     */
    public static void validateRobotCreationResponse(JsonObject response, String expectedRobotType, String expectedRobotName) {
        LaunchResponseValidator.validateLaunchSuccessResponse(response, expectedRobotType, expectedRobotName);

        JsonObject state = response.getAsJsonObject(STATE_FIELD);
        assertEquals(expectedRobotType, state.get(MAKE_FIELD).getAsString(), 
                "Created robot should have correct type");
        
        System.out.println("Robot creation response validated for type: " + expectedRobotType);
    }

    /**
     * Validates capacity error response format
     */
    public static void validateCapacityErrorResponseFormat(JsonObject response) {
        assertTrue(response.has(RESULT_FIELD), "Response should have result field");
        assertTrue(response.has(DATA_FIELD), "Response should have data field");
        
        assertEquals(ERROR_RESULT, response.get(RESULT_FIELD).getAsString(), "Result should be ERROR");
        
        JsonObject data = response.getAsJsonObject(DATA_FIELD);
        assertTrue(data.has(MESSAGE_FIELD), "Data should have message field");
        assertEquals(CAPACITY_ERROR, data.get(MESSAGE_FIELD).getAsString(), "Message should match capacity error");
        
        System.out.println("Capacity error response format validated");
    }

    /**
     * Validates robot creation response for new protocol with custom shields and shots
     */
    public static void validateRobotCreationResponseProtocol(JsonObject response, String expectedRobotType, String expectedRobotName, int expectedShields, int expectedShots) {
        LaunchResponseValidator.validateLaunchSuccessResponse(response, expectedRobotType, expectedRobotName);
        JsonObject state = response.getAsJsonObject(STATE_FIELD);

        assertEquals(expectedRobotType, state.get(MAKE_FIELD).getAsString());
        assertEquals(expectedShields, state.get(SHIELDS_FIELD).getAsInt());
        assertEquals(expectedShots, state.get(SHOTS_FIELD).getAsInt());
    }

}
