package za.co.wethinkcode.robots.presentation.server;

import com.google.gson.JsonObject;

public class ServerResponseFormatter {
    public static JsonObject createResponse(String result, JsonObject data, JsonObject state) {
        JsonObject response = new JsonObject();
        response.addProperty("result", result);
        response.add("data", data);
        if (state != null) {
            response.add("state", state);
        }
        return response;
    }

    public static JsonObject createErrorResponse(String message) {
        JsonObject data = new JsonObject();
        data.addProperty("message", message);
        return createResponse("ERROR", data, null);
    }

    public static String formatConsoleResponse(String result, String message) {
        return String.format("Result: %s\nMessage: %s", result, message);
    }
}