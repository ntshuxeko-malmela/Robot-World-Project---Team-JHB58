package za.co.wethinkcode.robots.infrastructure.server;

import za.co.wethinkcode.robots.application.services.MultiServerEngine;

import java.io.IOException;
import java.util.Scanner;

/**
 * Utility class to handle safe shutdown of a MultiServerEngine instance
 * and optionally closing associated resources such as Scanner.
 */
public class ServerShutdownHelper {

    /**
     * Shuts down the given server safely, handling any IOExceptions.
     *
     * @param server The MultiServerEngine instance to shut down.
     */
    public static void shutdownServer(MultiServerEngine server) {
        try {
            server.shutdown();
        } catch (IOException e) {
            System.err.println("Error during shutdown: " + e.getMessage());
        }
    }

    /**
     * Adds a JVM shutdown hook to automatically shut down the server
     * and close the provided Scanner when the application exits.
     *
     * @param server  The MultiServerEngine instance to shut down.
     * @param scanner The Scanner instance to close.
     */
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

    /**
     * Shuts down the server and closes the Scanner immediately.
     * Handles any IOException that may occur during server shutdown.
     *
     * @param server  The MultiServerEngine instance to shut down.
     * @param scanner The Scanner instance to close.
     */
    public static void shutdownServerAndCloseScanner(MultiServerEngine server, Scanner scanner) {
        try {
            server.shutdown();
        } catch (IOException e) {
            System.out.println("Error shutting down: " + e.getMessage());
        }
        scanner.close();
    }
}
