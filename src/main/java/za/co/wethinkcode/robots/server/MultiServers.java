package za.co.wethinkcode.robots.server;

import za.co.wethinkcode.flow.Recorder;
import za.co.wethinkcode.robots.config.Config;
import za.co.wethinkcode.robots.command.DumpCommand;
import za.co.wethinkcode.robots.command.RobotsCommand;
import za.co.wethinkcode.robots.world.World;
import java.io.*;
import java.util.Arrays;
import java.util.Scanner;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MultiServers class to handle multiple client connections and server commands.
 * It initializes the server, accepts client connections, and processes commands.
 */
public class MultiServers {
    public static final ConcurrentHashMap<String, Server> clientHandlerMap = new ConcurrentHashMap<>();

    private static MultiServerEngine server;
    private static boolean isUnitTestMode = false;

    /**
     * Gets the server instance.
     *
     * @return The server instance
     *
     */
    public static MultiServerEngine getServer() {
        return server;
    }

    /**
     * Main method to start the server and handle commands.
     *
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        Config.loadConfig("config.properties");
        World worldInstance;
        if (args.length > 0){
            worldInstance = new World(false);
        }
        else {
            worldInstance = new World(true);
        }
        server = new MultiServerEngine(worldInstance);

        // ====== START OF MINIMAL CHANGE: allow port override from args ======
        int port = Config.PORT;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid port argument, using default from config: " + Config.PORT);
            }
        }


        try {
            server.start(port);
        } catch (IOException e) {
            System.err.println("Failed to bind to port: " + e.getMessage());
            return;
        }

        // Check if we're being called from a unit test or if no console is available
        boolean isUnitTest = System.console() == null ||
                            Thread.currentThread().getStackTrace().length > 0 &&
                            Arrays.stream(Thread.currentThread().getStackTrace())
                                  .anyMatch(frame -> frame.getClassName().contains("Test") &&
                                           !frame.getClassName().contains("AcceptanceTest"));

        // Also check for specific test environment indicators
        boolean isTestEnvironment = System.getProperty("maven.test.skip") != null ||
                                   System.getProperty("surefire.test.class.path") != null ||
                                   System.getProperty("test.mode") != null ||
                                   Thread.currentThread().getName().contains("surefire");

        // Only auto-shutdown during acceptance tests, not unit tests
        // Check if this is specifically an acceptance test run (not unit tests)
        boolean isAcceptanceTestRun = System.getProperty("test") != null &&
                                     (System.getProperty("test").contains("AcceptanceTest") ||
                                      System.getProperty("test").contains("acceptance_test"));

        if (isAcceptanceTestRun) {
            System.out.println("Running during acceptance test, shutting down immediately...");
            try {
                server.shutdown();
            } catch (IOException e) {
                System.err.println("Error during shutdown: " + e.getMessage());
            }
            return;
        }

        // If this is a unit test or test environment, don't start the command-line interface
        if (isUnitTest || isTestEnvironment) {
            isUnitTestMode = true; // Set the flag for other methods to use
            System.out.println("Running in unit test mode, skipping command-line interface...");

            // Add a timeout mechanism to prevent hanging
            Thread timeoutThread = new Thread(() -> {
                try {
                    Thread.sleep(30000); // 30 second timeout for tests (safety net only)
                    System.out.println("Unit test timeout reached, forcing shutdown...");
                    try {
                        server.shutdown();
                    } catch (IOException e) {
                        System.err.println("Error during forced shutdown: " + e.getMessage());
                    }
                    // Force exit if server doesn't shut down gracefully
                    Thread.sleep(500);
                    System.out.println("Test timeout completed, returning...");
                    // Don't call System.exit() during tests - just return
                } catch (InterruptedException e) {
                    // Timeout thread was interrupted, normal shutdown
                    System.out.println("Timeout thread interrupted, normal shutdown");
                }
            });
            timeoutThread.setDaemon(true);
            timeoutThread.start();

            // Just keep the server running without the command-line interface
            // The test will shut it down when needed
            try {
                // Keep the main thread alive but don't block on input
                while (!Thread.currentThread().isInterrupted() && !server.isClosed()) {
                    Thread.sleep(50); // Very short sleep for responsive shutdown
                }
            } catch (InterruptedException e) {
                System.out.println("Server thread interrupted, shutting down...");
                timeoutThread.interrupt(); // Stop the timeout thread
            } catch (Exception e) {
                System.out.println("Server error, shutting down: " + e.getMessage());
            }

            // Ensure cleanup
            try {
                if (!server.isClosed()) {
                    server.shutdown();
                }
            } catch (IOException e) {
                System.err.println("Error during cleanup shutdown: " + e.getMessage());
            }

            // Stop the timeout thread
            timeoutThread.interrupt();
            System.out.println("Unit test mode completed, exiting main method");
            return;
        }

        Scanner scanner = new Scanner(System.in);

        // Add shutdown hook for graceful termination
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                server.shutdown();
                scanner.close();
            } catch (IOException e) {
                System.err.println("Error during shutdown: " + e.getMessage());
            }
        }));

        // Check if we're in a test environment that might not have console input
        boolean isConsoleTestEnvironment = System.console() == null;

        // Also check if this is specifically a unit test for MultiServer
        boolean isMultiServerTest = System.getProperty("test") != null &&
                                   System.getProperty("test").contains("MultiServerTest");

        if (isConsoleTestEnvironment) {
            // In test environment, use a timeout-based approach
            // Use a short timeout for all test environments to prevent hanging
            int timeoutSeconds = 3;

            Thread inputThread = new Thread(() -> {
                try {
                    while (true) {
                        System.out.print("Server Command> ");

                        String command;
                        try {
                            if (!scanner.hasNextLine()) {
                                Thread.sleep(100);
                                continue;
                            }
                            command = scanner.nextLine().toLowerCase().trim();
                        } catch (Exception e) {
                            System.out.println("Input error, shutting down server: " + e.getMessage());
                            try {
                                server.shutdown();
                            } catch (IOException ioException) {
                                System.err.println("Error shutting down server: " + ioException.getMessage());
                            }
                            return; // Exit the main method instead of breaking the loop
                        }

                        switch (command) {
                            case "quit":
                            case "shutdown":
                                System.out.println("Shutting down server...");
                                server.broadcastMessage("quit");
                                try {
                                    server.shutdown();
                                } catch (IOException e) {
                                    System.out.println("Error shutting down: " + e.getMessage());
                                }
                                return; // Return instead of System.exit() to avoid JVM termination
                            case "dump":
                                DumpCommand.getInstance().dump(worldInstance);
                                break;
                            case "robots":
                                RobotsCommand.getInstance().printRobots(worldInstance);
                                break;
                            default:
                                System.out.println("Unknown command: " + command);
                                break;
                        }
                    }
                } catch (Exception e) {
                    System.out.println("Input thread error: " + e.getMessage());
                }
            });

            inputThread.setDaemon(true);
            inputThread.start();

            // Wait for the input thread or timeout in test environment
            try {
                inputThread.join(timeoutSeconds * 1000);
                if (inputThread.isAlive()) {
                    System.out.println("Timeout reached, shutting down server...");
                    inputThread.interrupt();
                }
            } catch (InterruptedException e) {
                System.out.println("Server interrupted, shutting down...");
            }
        } else {
            // Normal console environment - use standard input handling
            while (true) {
                System.out.print("Server Command> ");

                String command;
                try {
                    command = scanner.nextLine().toLowerCase().trim();
                } catch (Exception e) {
                    System.out.println("Input error, shutting down server: " + e.getMessage());
                    break;
                }

                switch (command) {
                    case "quit":
                    case "shutdown":
                        System.out.println("Shutting down server...");
                        server.broadcastMessage("quit");
                        try {
                            server.shutdown();
                        } catch (IOException e) {
                            System.out.println("Error shutting down: " + e.getMessage());
                        }
                        return; // Return instead of System.exit() to avoid JVM termination
                    case "dump":
                        DumpCommand.getInstance().dump(worldInstance);
                        break;
                    case "robots":
                        RobotsCommand.getInstance().printRobots(worldInstance);
                        break;
                    default:
                        System.out.println("Unknown command: " + command);
                        break;
                }
            }
        }

        // Cleanup when exiting the loop
        try {
            server.shutdown();
        } catch (IOException e) {
            System.out.println("Error shutting down: " + e.getMessage());
        }
        scanner.close();
    }


    static {
        new Recorder().logRun();
    }

    /**
     * Prints the server command prompt.
     * Suppresses output during unit tests to prevent hanging.
     */
    public static void printServerPrompt() {
        // Only print prompt if not in unit test mode
        if (!isUnitTestMode) {
            System.out.print("\nServer Command> ");
        }
    }
}
