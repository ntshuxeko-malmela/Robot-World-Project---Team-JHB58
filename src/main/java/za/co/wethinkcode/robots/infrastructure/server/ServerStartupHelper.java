package za.co.wethinkcode.robots.infrastructure.server;

import za.co.wethinkcode.robots.application.services.MultiServerEngine;

import java.io.IOException;

/**
 * Utility class to handle starting a MultiServerEngine instance.
 */
public class ServerStartupHelper {

    /**
     * Attempts to start the server on the specified port.
     *
     * @param server The MultiServerEngine instance to start.
     * @param port   The port number to bind the server to.
     * @return true if the server started successfully, false if an IOException occurred.
     */
    public static boolean startServer(MultiServerEngine server, int port) {
        try {
            server.start(port);
            return true;
        } catch (IOException e) {
            System.err.println("Failed to bind to port: " + e.getMessage());
            return false;
        }
    }
}
