package za.co.wethinkcode.robots.presentation.server.console;

import za.co.wethinkcode.robots.application.services.MultiServerEngine;
import za.co.wethinkcode.robots.application.services.WorldInstanceHelper;
import za.co.wethinkcode.robots.domain.maze.Maze;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.infrastructure.config.Config;
import za.co.wethinkcode.robots.infrastructure.persistence.WorldDatabaseManager;
import za.co.wethinkcode.robots.infrastructure.server.ServerShutdownHelper;
import za.co.wethinkcode.robots.infrastructure.server.ServerStartupHelper;
import za.co.wethinkcode.robots.infrastructure.server.TestEnvironmentHelper;
import za.co.wethinkcode.robots.infrastructure.server.UnitTestModeHandler;
import za.co.wethinkcode.robots.presentation.api.ApiServer;
import za.co.wethinkcode.robots.presentation.server.Server;
import za.co.wethinkcode.robots.presentation.server.ServerCommandHandler;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * Manages multiple server instances, including a MultiServerEngine and an API server,
 * with support for console commands and test mode handling.
 */
public class MultiServers {
    private static World world;
    private static MultiServerEngine serverEngine;
    private static ApiServer apiServer;
    private static final Map<String, Server> clientHandlerMap = new HashMap<>();

    private String obstacle;
    private int port;

    /**
     * Initializes the MultiServers instance with command-line arguments.
     *
     * @param args Command-line arguments (e.g., -p for port, -o for obstacle mode)
     */
    public MultiServers(String[] args) {
        this.port = 5000;
        this.obstacle = "none";

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "-p":
                    if (i + 1 < args.length) {
                        try {
                            this.port = Integer.parseInt(args[i + 1]);
                            i++;
                        } catch (NumberFormatException e) {
                            System.err.println("Invalid port number: " + args[i + 1] + ", using default port " + this.port);
                        }
                    }
                    break;
                case "-o":
                    if (i + 1 < args.length) {
                        this.obstacle = args[i + 1];
                        i++;
                    }
                    break;
            }
        }
    }

    public String getObstacle() {
        return obstacle;
    }

    public int getPort() {
        return port;
    }

    /**
     * Main entry point to start the server and API instances.
     *
     * @param args Command-line arguments for port and obstacle configuration
     */
    public static void main(String[] args) {
        Config.loadConfig("config.properties");

        MultiServers command = new MultiServers(args);
        Maze maze = new Maze(command.getObstacle());
        world = WorldInstanceHelper.createInstance(command, maze, ObstacleType.BOTTOMLESS_PIT);
        ServerCommandHandler commandHandler = new ServerCommandHandler(world, new WorldDatabaseManager("robotWorldsPU"));

        serverEngine = new MultiServerEngine(world, commandHandler);
        apiServer = new ApiServer("robotWorldsPU");

        boolean isUnitTestMode = Boolean.parseBoolean(System.getProperty("unit.test.mode", "false"));
        if (isUnitTestMode) {
            UnitTestModeHandler.handleUnitTestMode(serverEngine, () -> System.setProperty("unit.test.running", "true"));
        } else {
            if (startServers(command.getPort())) {
                handleConsoleInput();
            } else {
                System.err.println("Server startup failed. Exiting.");
                System.exit(1);
            }
        }

        if (TestEnvironmentHelper.shouldExitAfterAcceptanceTest()) {
            System.exit(0);
        }
    }

    private static boolean startServers(int port) {
        try {
            if (ServerStartupHelper.startServer(serverEngine, port)) {
                apiServer.start(5050);
                System.out.println("Servers started successfully on port " + port + " (API on 5050)");
                return true;
            } else {
                System.err.println("Failed to start MultiServerEngine on port " + port);
                return false;
            }
        } catch (Exception e) {
            System.err.println("Error starting servers: " + e.getMessage());
            return false;
        }
    }

    private static void handleConsoleInput() {
        Scanner scanner = new Scanner(System.in);
        ServerShutdownHelper.addShutdownHook(serverEngine, scanner);

        while (true) {
            printServerPrompt();
            String input = scanner.nextLine().trim().toLowerCase();
            switch (input) {
                case "quit":
                    ServerShutdownHelper.shutdownServerAndCloseScanner(serverEngine, scanner);
                    apiServer.stop();
                    System.out.println("Server shutdown complete.");
                    return;
                case "clients":
                    listClients();
                    break;
                case "status":
                    displayWorldStatus();
                    break;
                case "restart":
                    restartServers();
                    break;
                case "help":
                    displayHelp();
                    break;
                default:
                    System.out.println("Unknown command: " + input + ". Type 'help' for available commands.");
                    break;
            }
        }
    }

    private static void listClients() {
        synchronized (clientHandlerMap) {
            if (clientHandlerMap.isEmpty()) {
                System.out.println("No clients connected.");
            } else {
                System.out.println("Connected clients: " + clientHandlerMap.size());
                for (Map.Entry<String, Server> entry : clientHandlerMap.entrySet()) {
                    System.out.println(" - Client ID: " + entry.getKey());
                }
            }
        }
    }

    private static void displayWorldStatus() {
        System.out.println("World Status:");
        System.out.println(" - Width: " + Config.WIDTH);
        System.out.println(" - Height: " + Config.HEIGHT);
        System.out.println(" - Obstacle Mode: " + Config.OBSTACLE_MODE);
        System.out.println(" - Port: " + Config.PORT);
        System.out.println(" - Database: " + Config.DB_PATH);
        if (world != null) {
            System.out.println(" - Robots in World: " + world.getRobots().size());
        } else {
            System.out.println(" - World: Not initialized");
        }
    }

    private static void restartServers() {
        System.out.println("Restarting servers...");
        ServerShutdownHelper.shutdownServerAndCloseScanner(serverEngine, null);
        apiServer.stop();
        if (startServers(Config.PORT)) {
            System.out.println("Servers restarted successfully");
        } else {
            System.err.println("Failed to restart servers");
        }
    }

    private static void displayHelp() {
        System.out.println("Available commands:");
        System.out.println("  clients  - List all connected clients");
        System.out.println("  status   - Display world and server status");
        System.out.println("  restart  - Restart the server");
        System.out.println("  quit     - Shutdown the server and exit");
        System.out.println("  help     - Show this help message");
    }

    public static void printServerPrompt() {
        System.out.print("Server> ");
    }

    public static Map<String, Server> getClientHandlerMap() {
        return clientHandlerMap;
    }

    /**
     * Returns the MultiServerEngine instance managing the server.
     *
     * @return the MultiServerEngine instance, or null if not initialized
     */
    public static MultiServerEngine getServer() {
        return serverEngine; // Updated to return MultiServerEngine
    }

    public static void setWorldInstance(World newWorld) {
        world = newWorld;
        if (serverEngine != null) {
            serverEngine.setWorld(world);
        }
        synchronized (clientHandlerMap) {
            for (Server server : clientHandlerMap.values()) {
                server.setWorld(newWorld);
            }
        }
    }

    public static World getWorld() {
        return world;
    }

    public static void setWorld(World world) {
        MultiServers.world = world;
    }
}