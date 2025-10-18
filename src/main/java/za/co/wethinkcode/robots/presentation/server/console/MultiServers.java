package za.co.wethinkcode.robots.presentation.server.console;

import za.co.wethinkcode.flow.Recorder;
import za.co.wethinkcode.robots.application.Commands.server.DumpCommand;
import za.co.wethinkcode.robots.application.Commands.server.RobotsCommand;
import za.co.wethinkcode.robots.application.services.MultiServerEngine;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.infrastructure.config.Config;
import za.co.wethinkcode.robots.presentation.server.Server;

import java.io.IOException;
import java.util.Scanner;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The MultiServers class manages multiple client connections,
 * runs the main server loop, and handles server-side commands
 * like "dump", "robots", and "shutdown".
 */
public class MultiServers {
    /** A map of active client handlers, keyed by their unique identifiers. */
    public static final ConcurrentHashMap<String, Server> clientHandlerMap = new ConcurrentHashMap<>();

    /** The active server engine handling client communication. */
    private static MultiServerEngine server;

    /** The current world instance shared across servers. */
    private static World worldInstance;

    /**
     * Returns the active MultiServerEngine instance.
     *
     * @return The server engine currently running.
     */
    public static MultiServerEngine getServer() {
        return server;
    }

    /**
     * Returns the current active world instance.
     *
     * @return The active World instance.
     */
    public static World getWorldInstance() {
        return worldInstance;
    }

    /**
     * Updates the current world instance (used when restoring or switching worlds).
     *
     * @param newWorld the new World instance to set as active
     */
    public static void setWorldInstance(World newWorld) {
        worldInstance = newWorld;
        if (server != null) {
            // Update the MultiServerEngine with the new world instance
            server.setWorld(newWorld);
        }
        System.out.println("World instance has been updated for all active servers.");
    }

    /**
     * Main entry point for launching the MultiServers application.
     *
     * @param args Command line arguments (optional).
     */
    public static void main(String[] args) {
        Config.loadConfig("config.properties");

        // Determine if the world should be flat or default with obstacles
        if (args.length > 0) {
            worldInstance = new World(false);
        } else {
            worldInstance = new World(true);
        }

        // Initialize and start the multi-server engine
        server = new MultiServerEngine(worldInstance);
        try {
            server.start(Config.PORT);
        } catch (IOException e) {
            System.err.println("Failed to bind to port: " + e.getMessage());
            return;
        }

        // Command-line interface for server admin
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print("Server Command> ");
            String command = scanner.nextLine().toLowerCase().trim();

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
                    System.exit(0);
                    break;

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

    // Automatically record each server run
    static {
        new Recorder().logRun();
    }

    /**
     * Prints the server command prompt (mainly for consistent formatting).
     */
    public static void printServerPrompt() {
        System.out.print("\nServer Command> ");
    }
}
