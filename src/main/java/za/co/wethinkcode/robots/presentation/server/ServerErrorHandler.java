package za.co.wethinkcode.robots.presentation.server;

import com.google.gson.JsonObject;
import java.io.IOException;

public class ServerErrorHandler {

    /**
     * Handles IOException from network operations.
     * @param e The IOException to handle.
     * @param context The context of the error (e.g., "accepting", "reading", "writing").
     * @return A JSON error response.
     */
    public static JsonObject handleIOException(IOException e, String context) {
        return ServerResponseFormatter.createErrorResponse("Network error during " + context + ": " + e.getMessage());
    }

    /**
     * Handles invalid command input errors.
     * @param e The IllegalArgumentException to handle.
     * @return A JSON error response.
     */
    public static JsonObject handleInvalidCommand(IllegalArgumentException e) {
        return ServerResponseFormatter.createErrorResponse("Invalid command: " + e.getMessage());
    }

    /**
     * Handles general server errors.
     * @param e The Exception to handle.
     * @return A JSON error response.
     */
    public static JsonObject handleGeneralError(Exception e) {
        return ServerResponseFormatter.createErrorResponse("Server error: " + e.getMessage());
    }
}