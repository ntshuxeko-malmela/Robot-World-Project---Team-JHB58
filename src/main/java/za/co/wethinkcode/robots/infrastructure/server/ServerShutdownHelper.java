package za.co.wethinkcode.robots.infrastructure.server;

import za.co.wethinkcode.robots.application.services.MultiServerEngine;

import java.io.IOException;
import java.util.Scanner;

public class ServerShutdownHelper {
    
    public static void shutdownServer(MultiServerEngine server) {
        try {
            server.shutdown();
        } catch (IOException e) {
            System.err.println("Error during shutdown: " + e.getMessage());
        }
    }
    
    public static void addShutdownHook(MultiServerEngine server, Scanner scanner) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                server.shutdown();
                scanner.close();
            } catch (IOException e) {
                System.err.println("Error during shutdown: " + e.getMessage());
            }
        }));
    }
    
    public static void shutdownServerAndCloseScanner(MultiServerEngine server, Scanner scanner) {
        try {
            server.shutdown();
        } catch (IOException e) {
            System.out.println("Error shutting down: " + e.getMessage());
        }
        scanner.close();
    }
}
