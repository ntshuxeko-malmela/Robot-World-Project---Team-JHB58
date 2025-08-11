package za.co.wethinkcode.robots.infrastructure.server;

import za.co.wethinkcode.robots.application.services.MultiServerEngine;

import java.io.IOException;

public class ServerStartupHelper {
    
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
