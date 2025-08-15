package za.co.wethinkcode.robots.presentation.server;

import java.io.IOException;
import java.sql.SQLException;

public class ServerErrorHandler {
    public static void handleServerError(Exception e, String context) {
        String message = context + ": " + e.getMessage();
        System.err.println("[ERROR] " + message);
    }

    public static void handleConnectionError(IOException e, String context) {
        String message = context + ": " + e.getMessage();
        System.err.println("[ERROR] " + message);
    }

    public static void handleDatabaseError(SQLException e, String context) {
        String message = context + ": " + e.getMessage();
        System.err.println("[ERROR] " + message);
    }
}