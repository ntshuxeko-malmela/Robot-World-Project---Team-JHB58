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
        JsonObject response = new JsonObject();
        response.addProperty(RESULT_FIELD, SUCCESS_RESULT);

        JsonObject data = new JsonObject();
        data.addProperty(MESSAGE_FIELD, String.format(LAUNCH_SUCCESS_MESSAGE_FORMAT, robotName, robotType));
        response.add(DATA_FIELD, data);

        response.add(STATE_FIELD, createRobotState(robotType));
        return response;
    }

    public static JsonObject createExpectedDuplicateNameErrorResponse(String robotName) {
        JsonObject response = new JsonObject();
        response.addProperty(RESULT_FIELD, ERROR_RESULT);

        JsonObject data = new JsonObject();
        data.addProperty(MESSAGE_FIELD, String.format(DUPLICATE_NAME_ERROR, robotName));
        response.add(DATA_FIELD, data);

        return response;
    }

    public static JsonObject createExpectedCapacityErrorResponse() {
        JsonObject response = new JsonObject();
        response.addProperty(RESULT_FIELD, ERROR_RESULT);

        JsonObject data = new JsonObject();
        data.addProperty(MESSAGE_FIELD, CAPACITY_ERROR);
        response.add(DATA_FIELD, data);

        return response;
    }
    public static JsonObject createRobotState(String robotType) {
        JsonObject state = new JsonObject();
        JsonArray position = new JsonArray();
        position.add(0);
        position.add(0);
        state.add(POSITION_FIELD, position);
        state.addProperty(MAKE_FIELD, robotType);
        state.addProperty(DIRECTION_FIELD, DEFAULT_ROBOT_DIRECTION);
        state.addProperty(STATUS_FIELD, DEFAULT_ROBOT_STATUS);

        switch (robotType.toLowerCase()) {
            case "soldier":
                state.addProperty(SHIELDS_FIELD, SOLDIER_MAX_SHIELDS);
                state.addProperty(SHOTS_FIELD, SOLDIER_MAX_SHOTS);
                break;
            case "sniper":
                state.addProperty(SHIELDS_FIELD, SNIPER_MAX_SHIELDS);
                state.addProperty(SHOTS_FIELD, SNIPER_MAX_SHOTS);
                break;
            case "hitbot":
                state.addProperty(SHIELDS_FIELD, HITBOT_MAX_SHIELDS);
                state.addProperty(SHOTS_FIELD, HITBOT_MAX_SHOTS);
                break;
            default:
                state.addProperty(SHIELDS_FIELD, SOLDIER_MAX_SHIELDS);
                state.addProperty(SHOTS_FIELD, SOLDIER_MAX_SHOTS);
        }

        return state;
    }
}
