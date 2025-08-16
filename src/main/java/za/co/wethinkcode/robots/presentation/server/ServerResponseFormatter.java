package za.co.wethinkcode.robots.presentation.server;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.domain.robot.Robot;

public class ServerResponseFormatter {

    /**
     * Creates a success response with data and message.
     * @param data The data to include in the response.
     * @param message The message to include.
     * @return The JSON response object.
     */
    public static JsonObject createSuccessResponse(JsonObject data, String message) {
        JsonObject response = new JsonObject();
        response.addProperty("result", "OK");
        response.add("data", data != null ? data : new JsonObject());
        response.getAsJsonObject("data").addProperty("message", message);
        return response;
    }

    /**
     * Creates an error response with a message.
     * @param message The error message.
     * @return The JSON response object.
     */
    public static JsonObject createErrorResponse(String message) {
        JsonObject response = new JsonObject();
        response.addProperty("result", "ERROR");
        JsonObject data = new JsonObject();
        data.addProperty("message", message);
        response.add("data", data);
        return response;
    }

    /**
     * Formats a state response for a robot.
     * @param robot The robot to format state for.
     * @return The JSON state object.
     */
    public static JsonObject formatRobotState(Robot robot) {
        JsonObject state = new JsonObject();
        state.addProperty("name", robot.getName());
        state.addProperty("position", robot.getPosition().toString());
        state.addProperty("make", robot.getType().toString());
        state.addProperty("direction", robot.getCurrentDirection().toString());
        state.addProperty("shields", robot.getShield());
        state.addProperty("shots", robot.getShots());
        state.addProperty("status", robot.getStatus().toString());
        return state;
    }

    /**
     * Formats a look command response.
     * @param objects The objects seen in the look command.
     * @return The JSON data object with objects array.
     */
    public static JsonObject formatLookResponse(JsonArray objects) {
        JsonObject data = new JsonObject();
        data.add("objects", objects);
        return data;
    }
}