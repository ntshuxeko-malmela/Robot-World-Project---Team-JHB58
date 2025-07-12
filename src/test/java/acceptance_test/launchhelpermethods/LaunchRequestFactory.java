package acceptance_test.launchhelpermethods;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import static acceptance_test.launchhelpermethods.LaunchTestConstants.*;

/**
 * Factory for creating launch request JSON objects
 */
public class LaunchRequestFactory {


    public static JsonObject createValidLaunchRequest(String robotType, String robotName) {
        JsonObject request = new JsonObject();
        request.addProperty(ROBOT_FIELD, robotName);
        request.addProperty(COMMAND_FIELD, LAUNCH_COMMAND);

        JsonArray arguments = new JsonArray();
        arguments.add(robotType);
        request.add(ARGUMENTS_FIELD, arguments);

        return request;
    }

    public static JsonObject createValidLaunchRequestProtocol(String robotType, String robotName, int maxShields, int maxShots){
        JsonObject request = new JsonObject();
        request.addProperty(ROBOT_FIELD, robotName);
        request.addProperty(COMMAND_FIELD, LAUNCH_COMMAND);

        JsonArray arguments = new JsonArray();
        arguments.add(robotType);
        arguments.add(maxShields);
        arguments.add(maxShots);
        request.add(ARGUMENTS_FIELD, arguments);

        return request;
    }


    public static JsonObject createInvalidLaunchRequest() {
        JsonObject request = new JsonObject();
        request.addProperty(ROBOT_FIELD, "");
        request.addProperty(COMMAND_FIELD, LAUNCH_COMMAND);
        request.add(ARGUMENTS_FIELD, new JsonArray());
        return request;
    }

    public static JsonObject createInvalidLaunchRequest(String robotType, String robotName) {
        JsonObject request = new JsonObject();
        request.addProperty(ROBOT_FIELD, robotName);
        request.addProperty(COMMAND_FIELD, LAUNCH_COMMAND);

        JsonArray arguments = new JsonArray();
        arguments.add(robotType);
        request.add(ARGUMENTS_FIELD, arguments);

        return request;
    }


    public static JsonObject createExpectedLaunchSuccessResponse(String robotType, String robotName) {
        JsonObject robotState = createRobotState(robotType);
        return createSuccessResponse(robotType, robotName, robotState);
    }

    public static JsonObject createExpectedLaunchSuccessResponseProtcol(String robotType, String robotName, int maxShields, int maxShots) {
        JsonObject robotState = createRobotStateProtocol(robotType, maxShields, maxShots);
        return createSuccessResponse(robotType, robotName, robotState);
    }
    
    private static JsonObject createSuccessResponse(String robotType, String robotName, JsonObject robotState) {
        JsonObject response = new JsonObject();
        response.addProperty(RESULT_FIELD, SUCCESS_RESULT);

        JsonObject data = new JsonObject();
        data.addProperty(MESSAGE_FIELD, String.format(LAUNCH_SUCCESS_MESSAGE_FORMAT, robotName, robotType));
        response.add(DATA_FIELD, data);

        response.add(STATE_FIELD, robotState);
        return response;
    }

    public static JsonObject createExpectedDuplicateNameErrorResponse(String robotName) {
        String errorMessage = String.format(DUPLICATE_NAME_ERROR, robotName);
        return createErrorResponse(errorMessage);
    }

    public static JsonObject createExpectedCapacityErrorResponse() {
        return createErrorResponse(CAPACITY_ERROR);
    }

    // Common helper method for error responses
    private static JsonObject createErrorResponse(String errorMessage) {
        JsonObject response = new JsonObject();
        response.addProperty(RESULT_FIELD, ERROR_RESULT);

        JsonObject data = new JsonObject();
        data.addProperty(MESSAGE_FIELD, errorMessage);
        response.add(DATA_FIELD, data);

        return response;
    }
    public static JsonObject createRobotState(String robotType) {
        RobotStats stats = getDefaultStatsForType(robotType);
        return createRobotStateWithStats(robotType, stats.shields, stats.shots);
    }

    public static JsonObject createRobotStateProtocol(String robotType, int maxShields, int maxShots) {
        return createRobotStateWithStats(robotType, maxShields, maxShots);
    }

    // Common helper method for creating robot state
    private static JsonObject createRobotStateWithStats(String robotType, int shields, int shots) {
        JsonObject state = new JsonObject();

        // Add position
        JsonArray position = new JsonArray();
        position.add(0);
        position.add(0);
        state.add(POSITION_FIELD, position);

        // Add basic properties
        state.addProperty(MAKE_FIELD, robotType);
        state.addProperty(DIRECTION_FIELD, DEFAULT_ROBOT_DIRECTION);
        state.addProperty(STATUS_FIELD, DEFAULT_ROBOT_STATUS);

        // Add combat stats
        state.addProperty(SHIELDS_FIELD, shields);
        state.addProperty(SHOTS_FIELD, shots);

        return state;
    }

    // Helper method to get default stats for robot type
    private static RobotStats getDefaultStatsForType(String robotType) {
        switch (robotType.toLowerCase()) {
            case "soldier":
                return new RobotStats(SOLDIER_MAX_SHIELDS, SOLDIER_MAX_SHOTS);
            case "sniper":
                return new RobotStats(SNIPER_MAX_SHIELDS, SNIPER_MAX_SHOTS);
            case "hitbot":
                return new RobotStats(HITBOT_MAX_SHIELDS, HITBOT_MAX_SHOTS);
            default:
                return new RobotStats(SOLDIER_MAX_SHIELDS, SOLDIER_MAX_SHOTS);
        }
    }

    // Helper class to encapsulate robot stats
    private static class RobotStats {
        final int shields;
        final int shots;

        RobotStats(int shields, int shots) {
            this.shields = shields;
            this.shots = shots;
        }
    }
}
