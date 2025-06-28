package acceptance_test.clienthelpermethods;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.client.Client;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import static acceptance_test.clienthelpermethods.TestConstants.*;

/**
 * Validator class for JSON request format validation
 * Handles validation of JSON structure, fields, and arguments for robot commands
 */
public class JsonValidator {

    /**
     * Validates the JSON format for a given command
     */
    public static void validateJsonFormat(String command, String expectedCommand, String[] arguments) {
        assertDoesNotThrow(() -> {
            JsonObject request = buildJsonCommandUsingReflection(command, TEST_ROBOT_NAME);
            validateJsonRequestStructure(request, expectedCommand, TEST_ROBOT_NAME, arguments);
        }, "JSON format should be valid for: " + command);
    }

    /**
     * Uses reflection to access the private buildJsonCommand method in Client class
     */
    public static JsonObject buildJsonCommandUsingReflection(String command, String robotName) throws Exception {
        Method buildJsonMethod = Client.class.getDeclaredMethod("buildJsonCommand", String.class, String.class);
        buildJsonMethod.setAccessible(true);
        return (JsonObject) buildJsonMethod.invoke(null, command, robotName);
    }

    /**
     * Validates the complete JSON request structure
     */
    public static void validateJsonRequestStructure(JsonObject request, String expectedCommand, String expectedRobotName, String[] expectedArguments) {
        validateRequiredFields(request);
        validateFieldValues(request, expectedCommand, expectedRobotName);
        validateArguments(request, expectedArguments);
        validateJsonStructure(request);
    }

    /**
     * Validates that all required fields are present in the JSON
     */
    public static void validateRequiredFields(JsonObject request) {
        assertTrue(request.has("robot"), "JSON should contain 'robot' field");
        assertTrue(request.has("command"), "JSON should contain 'command' field");
        assertTrue(request.has("arguments"), "JSON should contain 'arguments' field");
        assertTrue(request.get("arguments").isJsonArray(), "Arguments should be a JSON array");
    }

    /**
     * Validates the values of command and robot name fields
     */
    public static void validateFieldValues(JsonObject request, String expectedCommand, String expectedRobotName) {
        assertEquals(expectedCommand, request.get("command").getAsString(), "Command should match");
        assertEquals(expectedRobotName, request.get("robot").getAsString(), "Robot name should match");
    }

    /**
     * Validates the arguments array in the JSON request
     */
    public static void validateArguments(JsonObject request, String[] expectedArguments) {
        JsonArray args = request.get("arguments").getAsJsonArray();
        assertEquals(expectedArguments.length, args.size(), "Number of arguments should match");
        for (int i = 0; i < expectedArguments.length; i++) {
            validateSingleArgument(args.get(i), expectedArguments[i], i);
        }
    }

    /**
     * Validates a single argument, handling both string and numeric types
     */
    public static void validateSingleArgument(JsonElement arg, String expectedArgument, int index) {
        try {
            int expectedInt = Integer.parseInt(expectedArgument);
            assertEquals(expectedInt, arg.getAsInt(), "Argument " + index + " should match");
        } catch (NumberFormatException e) {
            assertEquals(expectedArgument, arg.getAsString(), "Argument " + index + " should match");
        }
    }

    /**
     * Validates the overall JSON structure has exactly 3 fields
     */
    public static void validateJsonStructure(JsonObject request) {
        assertEquals(3, request.size(), "JSON should have 3 fields: robot, command, arguments");
    }
}
