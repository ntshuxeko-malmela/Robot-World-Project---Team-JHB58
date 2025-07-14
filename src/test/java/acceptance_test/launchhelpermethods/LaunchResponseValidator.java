package acceptance_test.launchhelpermethods;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import static org.junit.jupiter.api.Assertions.*;
import static acceptance_test.launchhelpermethods.LaunchTestConstants.*;

public class LaunchResponseValidator {

    public static class RobotType {
        private final String type;

        public RobotType(String type) {
            this.type = type.toLowerCase();
        }

        public String getValue() {
            return type;
        }

        public boolean isValid() {
            return type.equals(SOLDIER_TYPE) || type.equals(SNIPER_TYPE) || type.equals(HITBOT_TYPE);
        }

        public RobotProperties getProperties() {
            switch (type) {
                case SOLDIER_TYPE: return new RobotProperties(SOLDIER_MAX_SHIELDS, SOLDIER_MAX_SHOTS);
                case SNIPER_TYPE: return new RobotProperties(SNIPER_MAX_SHIELDS, SNIPER_MAX_SHOTS);
                case HITBOT_TYPE: return new RobotProperties(HITBOT_MAX_SHIELDS, HITBOT_MAX_SHOTS);
                default: throw new IllegalArgumentException("Unknown robot type: " + type);
            }
        }
    }

    public static class RobotProperties {
        private final int shields;
        private final int shots;

        public RobotProperties(int shields, int shots) {
            this.shields = shields;
            this.shots = shots;
        }

        public int getShields() { return shields; }
        public int getShots() { return shots; }
    }

    public static void validateLaunchRequestFormat(JsonObject request) {
        assertTrue(request.has(ROBOT_FIELD) && request.has(COMMAND_FIELD) && request.has(ARGUMENTS_FIELD));
        assertEquals(LAUNCH_COMMAND, request.get(COMMAND_FIELD).getAsString());
        assertFalse(request.get(ROBOT_FIELD).getAsString().isEmpty());

        JsonArray args = request.getAsJsonArray(ARGUMENTS_FIELD);
        assertEquals(1, args.size());
        assertFalse(args.get(0).getAsString().isEmpty());

        RobotType robotType = new RobotType(args.get(0).getAsString());
        assertTrue(robotType.isValid());
    }

    public static void validateLaunchRequestFormatProtocol(JsonObject request) {
        assertTrue(request.has(ROBOT_FIELD) && request.has(COMMAND_FIELD) && request.has(ARGUMENTS_FIELD));
        assertEquals(LAUNCH_COMMAND, request.get(COMMAND_FIELD).getAsString());
        assertFalse(request.get(ROBOT_FIELD).getAsString().isEmpty());

        JsonArray args = request.getAsJsonArray(ARGUMENTS_FIELD);

        assertEquals(3, args.size());
        assertFalse(args.get(0).getAsString().isEmpty());
        RobotType robotType = new RobotType(args.get(0).getAsString());
        assertTrue(robotType.isValid());
        assertTrue(args.get(1).getAsInt() > 0, "Shield strength must be positive");
        assertTrue(args.get(2).getAsInt() > 0, "Shot count must be positive");
    }

    public static void validateLaunchSuccessResponse(JsonObject response, String expectedRobotType, String expectedRobotName) {
        assertTrue(response.has(RESULT_FIELD) && response.has(DATA_FIELD) && response.has(STATE_FIELD));
        assertEquals(SUCCESS_RESULT, response.get(RESULT_FIELD).getAsString());

        JsonObject data = response.getAsJsonObject(DATA_FIELD);
        String expectedMessage = String.format(LAUNCH_SUCCESS_MESSAGE_FORMAT, expectedRobotName, expectedRobotType);
        assertEquals(expectedMessage, data.get(MESSAGE_FIELD).getAsString());

        validateRobotState(response.getAsJsonObject(STATE_FIELD), new RobotType(expectedRobotType));
    }

    public static void validateRobotState(JsonObject state, RobotType expectedType) {
        String[] requiredFields = {POSITION_FIELD, MAKE_FIELD, DIRECTION_FIELD, SHIELDS_FIELD, SHOTS_FIELD, STATUS_FIELD};
        for (String field : requiredFields) {
            assertTrue(state.has(field));
        }

        assertEquals(expectedType.getValue(), state.get(MAKE_FIELD).getAsString());
        assertEquals(DEFAULT_ROBOT_DIRECTION, state.get(DIRECTION_FIELD).getAsString());
        assertEquals(DEFAULT_ROBOT_STATUS, state.get(STATUS_FIELD).getAsString());
        assertEquals(2, state.getAsJsonArray(POSITION_FIELD).size());

        RobotProperties props = expectedType.getProperties();
        assertEquals(props.getShields(), state.get(SHIELDS_FIELD).getAsInt());
        assertEquals(props.getShots(), state.get(SHOTS_FIELD).getAsInt());
    }

    public static void validateDuplicateNameError(JsonObject response, String expectedRobotName) {
        assertEquals(ERROR_RESULT, response.get(RESULT_FIELD).getAsString());
        JsonObject data = response.getAsJsonObject(DATA_FIELD);
        String expectedMessage = String.format(DUPLICATE_NAME_ERROR, expectedRobotName);
        assertEquals(expectedMessage, data.get(MESSAGE_FIELD).getAsString());
    }

    public static void validateWorldCapacityError(JsonObject response) {
        assertEquals(ERROR_RESULT, response.get(RESULT_FIELD).getAsString());
        JsonObject data = response.getAsJsonObject(DATA_FIELD);
        assertEquals(CAPACITY_ERROR, data.get(MESSAGE_FIELD).getAsString());
    }

    public static void validateInvalidLaunchRequest(JsonObject request) {
        boolean hasValidStructure = hasValidRequestStructure(request);
        boolean hasValidName = hasValidRobotName(request);
        boolean hasValidArguments = hasValidArgumentsArray(request);
        boolean hasValidRobotType = hasValidRobotType(request);

        boolean isCompletelyValid = hasValidStructure && hasValidName && hasValidArguments && hasValidRobotType;
        assertFalse(isCompletelyValid, "Request should be invalid but appears to be valid");
    }

    private static boolean hasValidRequestStructure(JsonObject request) {
        return request.has(ROBOT_FIELD) &&
               request.has(COMMAND_FIELD) &&
               request.has(ARGUMENTS_FIELD);
    }

    private static boolean hasValidRobotName(JsonObject request) {
        return request.has(ROBOT_FIELD) &&
               !request.get(ROBOT_FIELD).getAsString().isEmpty();
    }

    private static boolean hasValidArgumentsArray(JsonObject request) {
        if (!request.has(ARGUMENTS_FIELD)) {
            return false;
        }
        JsonArray args = request.getAsJsonArray(ARGUMENTS_FIELD);
        return args.size() > 0;
    }

    private static boolean hasValidRobotType(JsonObject request) {
        if (!hasValidArgumentsArray(request)) {
            return false;
        }

        JsonArray args = request.getAsJsonArray(ARGUMENTS_FIELD);
        if (args.size() == 0 || args.get(0).getAsString().isEmpty()) {
            return false;
        }

        RobotType robotType = new RobotType(args.get(0).getAsString());
        return robotType.isValid();
    }

    public static void validateLaunchCommandOutput(String output, String expectedMessage) {
        assertTrue(output.contains("Testing valid launch command processing"));
        assertTrue(output.contains(expectedMessage));
        assertTrue(output.contains("Robot type: " + SOLDIER_TYPE));
        assertTrue(output.contains("Robot name: " + TEST_ROBOT_NAME));
    }

    public static void validateRobotCreationOutput(String output, String expectedMessage) {
        assertTrue(output.contains("Testing robot creation in world"));
        assertTrue(output.contains(expectedMessage));
    }

    public static void validateInvalidCommandOutput(String output, String expectedMessage) {
        assertTrue(output.contains("Testing invalid command format rejection"));
        assertTrue(output.contains(expectedMessage));
    }

    public static void validateMissingArgumentsOutput(String output, String expectedMessage) {
        assertTrue(output.contains("Testing missing arguments handling"));
        assertTrue(output.contains(expectedMessage));
    }

    public static void validateDuplicateNameOutput(String output, String expectedMessage) {
        assertTrue(output.contains("Testing duplicate name detection"));
        assertTrue(output.contains(expectedMessage));
    }

    public static void validateCapacityLimitOutput(String output, String expectedMessage) {
        assertTrue(output.contains("Testing world capacity limit enforcement"));
        assertTrue(output.contains(expectedMessage));
    }

    public static void validateCapacityErrorOutput(String output, String expectedMessage) {
        assertTrue(output.contains("Testing capacity error response format"));
        assertTrue(output.contains(expectedMessage));
    }

    public static void testInvalidLaunchFormat(String robotType, String robotName) {
        try {
            JsonObject invalidRequest = LaunchRequestFactory.createInvalidLaunchRequest(robotType, robotName);
            validateInvalidLaunchRequest(invalidRequest);
            System.out.println("Invalid format rejected: type='" + robotType + "', name='" + robotName + "'");
        } catch (Exception e) {
            System.out.println("Invalid format properly rejected with exception: " + e.getMessage());
        }
    }

    public static void validateObstacleAvoidanceOutput(String output, String expectedMessage) {
        assertTrue(output.contains(expectedMessage));
        assertTrue(output.contains("Robot avoids all obstacles"));
        assertTrue(output.contains("Robot position:"));
    }

    public static void validateObstacleWorldCapacityOutput(String output, String expectedMessage) {
        assertTrue(output.contains(expectedMessage));
        assertTrue(output.contains("World with obstacles is full and error message is correct"));
        assertTrue(output.contains("All valid positions occupied"));
        assertTrue(output.contains("Obstacles and existing robots remain unaffected"));
        assertTrue(output.contains("No more space in this world"));
    }
}
