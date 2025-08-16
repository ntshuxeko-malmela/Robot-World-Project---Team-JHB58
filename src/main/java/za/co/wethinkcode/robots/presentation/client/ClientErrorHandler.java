package za.co.wethinkcode.robots.presentation.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import za.co.wethinkcode.robots.infrastructure.config.Config;

import java.io.IOException;

public class ClientErrorHandler {

    /**
     * Handles IOException from network operations.
     * @param e The IOException to handle.
     * @param context The context of the error (e.g., "connecting", "sending", "receiving").
     */
    public static void handleIOException(IOException e, String context) {
        System.err.println("Network error during " + context + ": " + e.getMessage());
        System.err.println("Is the server running on " + Config.HOST + ":" + Config.PORT + "?");
    }

    /**
     * Handles invalid command input errors.
     * @param e The IllegalArgumentException to handle.
     * @param robotName The name of the robot for prompt.
     */
    public static void handleInvalidCommand(IllegalArgumentException e, String robotName) {
        System.out.println("Invalid command: " + e.getMessage());
        System.out.print(robotName + " > ");
    }

    /**
     * Handles server response errors.
     * @param response The server response as a JSON string.
     * @param robotName The name of the robot for prompt.
     */
    public static void handleServerResponseError(String response, String robotName) {
        try {
            JsonObject responseJson = JsonParser.parseString(response).getAsJsonObject();
            String result = responseJson.has("result") ? responseJson.get("result").getAsString() : "unknown";
            if (!"OK".equalsIgnoreCase(result)) {
                String message = responseJson.has("data") && responseJson.getAsJsonObject("data").has("message")
                        ? responseJson.getAsJsonObject("data").get("message").getAsString()
                        : "Unknown server error";
                System.out.println("Server error: " + message);
                System.out.print(robotName + " > ");
            }
        } catch (Exception e) {
            System.out.println("Bad server response: " + response);
            System.out.print(robotName + " > ");
        }
    }
}