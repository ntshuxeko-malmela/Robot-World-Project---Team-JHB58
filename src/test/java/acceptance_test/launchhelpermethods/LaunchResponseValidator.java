package acceptance_test.launchhelpermethods;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import static org.junit.jupiter.api.Assertions.*;
import static acceptance_test.launchhelpermethods.LaunchTestConstants.*;

/**
 * Validator for launch responses and requests
 */
public class LaunchResponseValidator {

    /**
     * Validates launch success response format
     */

    public static void validateLaunchRequestFormat(JsonObject request){
        assertTrue(request.has(ROBOT_FIELD), "Request should have robot field");
        assertTrue(request.has(COMMAND_FIELD), "Request should have command field");
        assertTrue(request.has(ARGUMENTS_FIELD), "Request should have arguments field");
        assertEquals(LAUNCH_COMMAND, request.get(COMMAND_FIELD).getAsString(), "Command should be launch");
        assertFalse(request.get(ROBOT_FIELD).getAsString().isEmpty(), "Robot name should not be empty");

        JsonArray args = request.getAsJsonArray(ARGUMENTS_FIELD);
        assertEquals(1, args.size(), "Launch request should have 1 argument");
        assertFalse(args.get(0).getAsString().isEmpty(), "Robot type should not be empty");

        String robotType = args.get(0).getAsString().toLowerCase();
        assertTrue(robotType.equals(SOLDIER_TYPE) || robotType.equals(SNIPER_TYPE) || robotType.equals(HITBOT_TYPE),
                "Robot type should be one of: " + SOLDIER_TYPE + ", " + SNIPER_TYPE + ", " + HITBOT_TYPE);
    }

    /**
     * Validates launch success response
     */
    public static void validateLaunchSuccessResponse(JsonObject response, String expectedRobotType, String expectedRobotName) {
        assertTrue(response.has(RESULT_FIELD), "Response should have result field");
        assertTrue(response.has(DATA_FIELD), "Response should have data field");
        assertTrue(response.has(STATE_FIELD), "Response should have state field");

        assertEquals(SUCCESS_RESULT, response.get(RESULT_FIELD).getAsString(), "Result should be OK");

        JsonObject data = response.getAsJsonObject(DATA_FIELD);
        assertTrue(data.has(MESSAGE_FIELD), "Data should have message field");

        String expectedMessage = String.format(LAUNCH_SUCCESS_MESSAGE_FORMAT, expectedRobotName, expectedRobotType);
        assertEquals(expectedMessage, data.get(MESSAGE_FIELD).getAsString(), "Message should match expected launch success message");

        validateRobotState(response.getAsJsonObject(STATE_FIELD), expectedRobotType);
    }

    /**
     * Validates robot state
     */
    public static void validateRobotState(JsonObject state, String expectedRobotType) {
        assertTrue(state.has(POSITION_FIELD), "State should have position field");
        assertTrue(state.has(MAKE_FIELD), "State should have make field");
        assertTrue(state.has(DIRECTION_FIELD), "State should have direction field");
        assertTrue(state.has(SHIELDS_FIELD), "State should have shields field");
        assertTrue(state.has(SHOTS_FIELD), "State should have shots field");
        assertTrue(state.has(STATUS_FIELD), "State should have status field");

        assertEquals(expectedRobotType, state.get(MAKE_FIELD).getAsString(), "Robot type should match expected type");
        assertEquals(DEFAULT_ROBOT_DIRECTION, state.get(DIRECTION_FIELD).getAsString(), "Direction should be NORTH");
        assertEquals(DEFAULT_ROBOT_STATUS, state.get(STATUS_FIELD).getAsString(), "Status should be NORMAL");

        JsonArray position = state.getAsJsonArray(POSITION_FIELD);
        assertEquals(2,position.size(), "Position should have 2 coordinates");
        validateRobotTypeProperties(state, expectedRobotType);
    }

    /**
     * Validates robot type properties
     */
    public static void validateRobotTypeProperties(JsonObject state, String expectedRobotType) {
        int expectedShields = 0;
        int expectedShots = 0;

        switch (expectedRobotType.toLowerCase()) {
            case SOLDIER_TYPE:
                expectedShields = SOLDIER_MAX_SHIELDS;
                expectedShots = SOLDIER_MAX_SHOTS;
                break;
            case SNIPER_TYPE:
                expectedShields = SNIPER_MAX_SHIELDS;
                expectedShots = SNIPER_MAX_SHOTS;
                break;
            case HITBOT_TYPE:
                expectedShields = HITBOT_MAX_SHIELDS;
                expectedShots = HITBOT_MAX_SHOTS;
                break;
            default:
                fail("Unknown robot type: " + expectedRobotType);
                return;
        }

        assertEquals(expectedShields,state.get(SHIELDS_FIELD).getAsInt(), "Shields should match expected value" + expectedRobotType);
        assertEquals(expectedShots,state.get(SHOTS_FIELD).getAsInt(), "Shots should match expected value" + expectedRobotType);
    }

    /**
     * Validates duplicate name error response
     */
    public static void validateDuplicateNameError(JsonObject response, String expectedRobotName) {
        assertEquals(ERROR_RESULT, response.get(RESULT_FIELD).getAsString(), "Result should be ERROR");

        JsonObject data = response.getAsJsonObject(DATA_FIELD);
        String expectedMessage = String.format(DUPLICATE_NAME_ERROR, expectedRobotName);
        assertEquals(expectedMessage, data.get(MESSAGE_FIELD).getAsString(), "Message should match expected duplicate name error");
    }

    /**
     * validates capacity error response
     */
    public static void validateWorldCapacityError(JsonObject response) {
        assertEquals(ERROR_RESULT, response.get(RESULT_FIELD).getAsString(), "Result should be ERROR");

        JsonObject data = response.getAsJsonObject(DATA_FIELD);
        assertEquals(CAPACITY_ERROR, data.get(MESSAGE_FIELD).getAsString(), "Message should match expected capacity error");
    }

    /**
     * Validates invalid launch request
     */
    public static void validateInvalidLaunchRequest(JsonObject request) {
        boolean isInvalid = false;
        if (!request.has(ROBOT_FIELD) || !request.has(COMMAND_FIELD) || !request.has(ARGUMENTS_FIELD)){
            isInvalid = true;
        }else if(request.get(ROBOT_FIELD).getAsString().isEmpty()){
            isInvalid = true;
        }else if(request.getAsJsonArray(ARGUMENTS_FIELD).size() == 0){
            isInvalid = true;
        }else if(request.getAsJsonArray(ARGUMENTS_FIELD).get(0).getAsString().isEmpty()) {
            isInvalid = true;
        }else {
            String robotType = request.getAsJsonArray(ARGUMENTS_FIELD).get(0).getAsString().toLowerCase();
            if (!robotType.equals(SOLDIER_TYPE) && !robotType.equals(SNIPER_TYPE) && !robotType.equals(HITBOT_TYPE)) {
                isInvalid = true;
            }
        }

        assertTrue(isInvalid, "Request should be invalid");
    }

    /**
     * Validates launch command output
     */
    public static void validateLaunchCommandOutput(String output, String expectedMessage) {
        assertTrue(output.contains("Testing valid launch command processing"), "Test description should be displayed");
        assertTrue(output.contains(expectedMessage), "Expected validation message should be displayed");
        assertTrue(output.contains("Robot type: " + SOLDIER_TYPE), "Robot type should be displayed");
        assertTrue(output.contains("Robot name: " + TEST_ROBOT_NAME), "Robot name should be displayed");
    }

    /**
     * Validates robot creation output
     */
    public static void validateRobotCreationOutput(String output, String expectedMessage) {
        assertTrue(output.contains("Testing robot creation in world"), "Test description should be displayed");
        assertTrue(output.contains(expectedMessage), "Expected validation message should be displayed");
    }

    /**
     * Validates invalid command output
     */
    public static void validateInvalidCommandOutput(String output, String expectedMessage) {
        assertTrue(output.contains("Testing invalid command format rejection"), "Test description should be displayed");
        assertTrue(output.contains(expectedMessage), "Expected validation message should be displayed");
    }

    /**
     * Validates missing arguments output
     */
    public static void validateMissingArgumentsOutput(String output, String expectedMessage) {
        assertTrue(output.contains("Testing missing arguments handling"), "Test description should be displayed");
        assertTrue(output.contains(expectedMessage), "Expected validation message should be displayed");
    }

    /**
     * Validates duplicate name output
     */
    public static void validateDuplicateNameOutput(String output, String expectedMessage) {
        assertTrue(output.contains("Testing duplicate name detection"), "Test description should be displayed");
        assertTrue(output.contains(expectedMessage), "Expected validation message should be displayed");
    }

    /**
     * Validates capacity limit output
     */
    public static void validateCapacityLimitOutput(String output, String expectedMessage) {
        assertTrue(output.contains("Testing world capacity limit enforcement"), "Test description should be displayed");
        assertTrue(output.contains(expectedMessage), "Expected validation message should be displayed");
    }

    /**
     * Validates capacity error output
     */
    public static void validateCapacityErrorOutput(String output, String expectedMessage) {
        assertTrue(output.contains("Testing capacity error response format"), "Test description should be displayed");
        assertTrue(output.contains(expectedMessage), "Expected validation message should be displayed");
    }

    /**
     * Tests invalid launch format
     */
    public static void testInvalidLaunchFormat(String robotType, String robotName) {
        try {
            JsonObject invalidRequest = LaunchRequestFactory.createInvalidLaunchRequest(robotType, robotName);
            validateInvalidLaunchRequest(invalidRequest);
            System.out.println("Invalid format rejected: type='" + robotType + "', name='" + robotName + "'");
        } catch (Exception e) {
            System.out.println("Invalid format properly rejected with exception: " + e.getMessage());
        }
    }
}
