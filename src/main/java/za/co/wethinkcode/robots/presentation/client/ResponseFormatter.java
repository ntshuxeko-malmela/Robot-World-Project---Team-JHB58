package za.co.wethinkcode.robots.presentation.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Formats server responses for client display.
 */
public class ResponseFormatter {

    /**
     * Formats a server response JSON string for console output.
     *
     * @param responseJson The JSON response string
     * @return Formatted string for display
     */
    public static String formatServerResponse(String responseJson) {
        try {
            JsonObject response = JsonParser.parseString(responseJson).getAsJsonObject();
            StringBuilder formatted = new StringBuilder();
            formatted.append("Result: ").append(response.get("result").getAsString()).append("\n");
            if (response.has("data")) {
                JsonObject data = response.getAsJsonObject("data");
                if (data.has("message")) {
                    formatted.append("Message: ").append(data.get("message").getAsString()).append("\n");
                }
                // Add more formatting for other data fields if needed
            }
            if (response.has("state")) {
                JsonObject state = response.getAsJsonObject("state");
                formatted.append("State:\n");
                formatted.append("  Position: ").append(state.get("position")).append("\n");
                formatted.append("  Direction: ").append(state.get("direction").getAsString()).append("\n");
                formatted.append("  Shields: ").append(state.get("shields").getAsInt()).append("\n");
                formatted.append("  Shots: ").append(state.get("shots").getAsInt()).append("\n");
                formatted.append("  Status: ").append(state.get("status").getAsString()).append("\n");
            }
            return formatted.toString();
        } catch (Exception e) {
            return "Invalid response: " + responseJson;
        }
    }

    /**
     * Formats a robot's state JsonObject for console output.
     *
     * @param stateJson The JsonObject containing the robot's state
     * @return Formatted string displaying the robot's state
     */
    public static String showState(JsonObject stateJson) {
        try {
            StringBuilder formatted = new StringBuilder();
            formatted.append("  State:\n");
            formatted.append("    Position: ").append(stateJson.get("position")).append("\n");
            formatted.append("    Direction: ").append(stateJson.get("direction").getAsString()).append("\n");
            formatted.append("    Shields: ").append(stateJson.get("shields").getAsInt()).append("\n");
            formatted.append("    Shots: ").append(stateJson.get("shots").getAsInt()).append("\n");
            formatted.append("    Status: ").append(stateJson.get("status").getAsString()).append("\n");
            return formatted.toString();
        } catch (Exception e) {
            return "Invalid state: " + stateJson.toString();
        }
    }
}