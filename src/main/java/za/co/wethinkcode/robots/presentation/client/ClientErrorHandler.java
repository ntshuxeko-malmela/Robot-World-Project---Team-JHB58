package za.co.wethinkcode.robots.presentation.client;

import java.io.IOException;
import java.net.SocketTimeoutException;

public class ClientErrorHandler {
    public static void handleClientError(Exception e, String context) {
        String message = context + ": " + e.getMessage();
        System.err.println("[ERROR] " + message);
    }

    public static void handleConnectionError(Exception e, String context) {
        String message = context + ": " + e.getMessage();
        if (e instanceof SocketTimeoutException) {
            message += " (Server may be slow or unreachable)";
        } else if (e instanceof IOException) {
            message += " (Check if server is running at " + ClientConfiguration.getInstance().getHost() + ":" +
                    ClientConfiguration.getInstance().getPort() + ")";
        }
        System.err.println("[ERROR] " + message);
    }

    public static void handleServerError(Exception e, String context) {
        String message = context + ": " + e.getMessage();
        System.err.println("[ERROR] " + message);
    }
}