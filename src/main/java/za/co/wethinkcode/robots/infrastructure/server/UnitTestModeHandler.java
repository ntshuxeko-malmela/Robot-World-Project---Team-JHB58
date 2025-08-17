package za.co.wethinkcode.robots.infrastructure.server;

import za.co.wethinkcode.robots.application.services.MultiServerEngine;

import java.io.IOException;

/**
 * Handles server behavior when running in unit test mode.
 * <p>
 * This class sets the server into a test-specific mode, starts a timeout thread
 * to prevent hanging tests, and ensures proper shutdown after testing completes.
 */
public class UnitTestModeHandler {

    /**
     * Configures the server for unit test mode and manages its lifecycle during tests.
     *
     * @param server          The MultiServerEngine instance to be managed.
     * @param setUnitTestMode A Runnable to perform any test-mode-specific setup.
     */
    public static void handleUnitTestMode(MultiServerEngine server, Runnable setUnitTestMode) {
        setUnitTestMode.run();

        // Start a daemon thread to prevent tests from hanging indefinitely
        Thread timeoutThread = new Thread(() -> {
            try {
                Thread.sleep(60000); // Timeout after 60 seconds
                System.out.println("Timeout thread interrupted, normal shutdown");
            } catch (InterruptedException e) {
                System.out.println("Timeout thread interrupted, normal shutdown");
            }
        });
        timeoutThread.setDaemon(true);
        timeoutThread.start();

        try {
            // Main loop waits for server closure or thread interruption
            while (!Thread.currentThread().isInterrupted() && !server.isClosed()) {
                Thread.sleep(100); // Reduce CPU usage with slight delay
            }
        } catch (InterruptedException e) {
            timeoutThread.interrupt();
        }

        try {
            if (!server.isClosed()) {
                server.shutdown();
            }
        } catch (IOException e) {
            System.err.println("Error during shutdown: " + e.getMessage());
        }

        timeoutThread.interrupt();
    }
}
