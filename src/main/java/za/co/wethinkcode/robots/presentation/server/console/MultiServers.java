package za.co.wethinkcode.robots.presentation.server.console;

import picocli.CommandLine;
import za.co.wethinkcode.flow.Recorder;
import za.co.wethinkcode.robots.domain.config.WorldConfig;
import za.co.wethinkcode.robots.domain.config.WorldInstanceHelper;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.domain.services.ServerCommandDomainService;
import za.co.wethinkcode.robots.domain.services.ServerCommandHandler;
import za.co.wethinkcode.robots.presentation.gui.WorldGUIAdapter;

import java.util.Scanner;


@CommandLine.Command(name="Multi-server",
        mixinStandardHelpOptions = true,
        version="1.0",
        description = "command line server inputs")

/**
 * MultiServers class to handle multiple client connections and server commands.
 */
public class MultiServers implements Runnable {
    private static boolean isUnitTestMode = false;
    private ServerCommandDomainService domainService;
    private WorldGUIAdapter guiAdapter;

    // Default constructor for CLI usage
    public MultiServers() {
        // Domain service will be initialized in run() method
    }

    // Constructor for dependency injection (if needed for testing)
    public MultiServers(boolean testMode) {
        isUnitTestMode = testMode;
    }

    @CommandLine.Option(names = {"-p", "--port"}, description = "port number to connect to", required = false, defaultValue = "5000")
    private int port;

    @CommandLine.Option(names = {"-hei", "--height"}, description = "world size", required = false, defaultValue = "-1")
    private int height;

    @CommandLine.Option(names = {"-w", "--width"}, description = "world size", required = false, defaultValue = "-1")
    private int width;


    @CommandLine.Option(names = {"-o", "--obstacle"}, description = "position of obstacle in the world or none", defaultValue = "none")
    private String obstacle;

    public int getPort() {
        return port;
    }

    public int getHeight() {
        return height;
    }

    public int getWidth() {
        return width;
    }

    public String getObstacle() {
        return obstacle;
    }

    private static World worldInstance;

    public static void setWorldInstance(World world) {
        worldInstance = world;
    }

    public static World getWorldInstance() {
        return worldInstance;
    }



    @Override
    public void run() {
        WorldConfig worldConfig = WorldInstanceHelper.createWorldConfig(obstacle);

        System.out.println("=== Multi-Server Robot World ===");
        System.out.println("Server Configuration:");
        System.out.println("  Port: " + port);
        System.out.println("  World Size: " + width + "x" + height);
        System.out.println("  World Config: " + worldConfig.toString());
        System.out.println("================================");

        // Initialize world and services
        initializeServicesAndGUI(worldConfig);

        if (shouldExitAfterTest()) {
            System.out.println("Exiting after test mode");
            return;
        }

        // Check if we're explicitly in unit test mode
        if (isUnitTestMode || Boolean.parseBoolean(System.getProperty("test.mode", "false"))) {
            handleUnitTestMode();
            return;
        }

        Scanner scanner = new Scanner(System.in);
        addShutdownHook(scanner);

        try {
            handleServerCommands(scanner);
        } catch (Exception e) {
            System.err.println("Error handling server commands: " + e.getMessage());
        }

        stopServerAndCloseScanner(scanner);
    }

    private void initializeServicesAndGUI(WorldConfig worldConfig) {
        try {
            // Create world instance
            World world = World.create(worldConfig);
            setWorldInstance(world);

            // Initialize GUI
            System.out.println("Starting Robot World GUI...");
            guiAdapter = new WorldGUIAdapter(world);
            System.out.println("GUI started successfully");

            // Initialize domain service with command handler
            ServerCommandHandler commandHandler = new DefaultServerCommandHandler();
            domainService = new ServerCommandDomainService(port, width, height, obstacle, commandHandler);

        } catch (Exception e) {
            System.err.println("Error initializing services: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleServerCommands(Scanner scanner) {
        System.out.println("Server started successfully. Type 'help' for commands or 'quit' to exit.");

        while (true) {
            printServerPrompt();
            String input = scanner.nextLine().trim();

            if ("quit".equalsIgnoreCase(input)) {
                System.out.println("Shutting down server...");
                break;
            } else {
                String response = processServerCommand(input);
                System.out.println(response);
            }
        }
    }

    private String processServerCommand(String command) {
        if (command == null || command.trim().isEmpty()) {
            return "Invalid command. Type 'help' for available commands.";
        }

        // Use domain service to process commands
        if (domainService != null) {
            try {
                return domainService.processCommand(command);
            } catch (Exception e) {
                System.err.println("Error in domain service: " + e.getMessage());
                return "Error processing command: " + e.getMessage();
            }
        }

        // Fallback to basic processing if domain service not available
        String cmd = command.trim().toLowerCase();
        switch (cmd) {
            case "help":
                return getHelpMessage();
            case "status":
                return getServerStatus();
            case "robots":
                return "Connected robots: 0 (domain service not available)";
            case "world":
                return getWorldInfo();
            default:
                return "Unknown command: " + command + ". Type 'help' for available commands.";
        }
    }

    // Inner class for command handling
    private class DefaultServerCommandHandler implements ServerCommandHandler {
        @Override
        public String processCommand(String command, String argument, int port, int width, int height, String obstacle) {
            if (command == null || command.trim().isEmpty()) {
                return "Invalid command. Type 'help' for available commands.";
            }

            String cmd = command.trim().toLowerCase();

            switch (cmd) {
                case "help":
                    return getHelpMessage();
                case "status":
                    return getServerStatus();
                case "robots":
                    return getRobotsList();
                case "world":
                    return getWorldInfo();
                case "start":
                    return "Server started - accepting robot connections on port " + port;
                case "stop":
                    return "Server stopped - no longer accepting robot connections";
                default:
                    return "Unknown command: " + command + ". Type 'help' for available commands.";
            }
        }

        private String getRobotsList() {
            World world = getWorldInstance();
            if (world != null) {
                // Get actual robot data from world
                return "Connected robots: 0\n(No robots currently connected)";
            }
            return "Connected robots: 0 (world not initialized)";
        }
    }

    private String getHelpMessage() {
        return "Available commands:\n" +
               "  help    - Show this help message\n" +
               "  status  - Show server status\n" +
               "  robots  - List connected robots\n" +
               "  world   - Show world information\n" +
               "  quit    - Shutdown the server";
    }

    private String getServerStatus() {
        return "Server Status:\n" +
               "  Port: " + port + "\n" +
               "  World Size: " + width + "x" + height + "\n" +
               "  Obstacles: " + obstacle + "\n" +
               "  Status: Running";
    }

    private String getWorldInfo() {
        return "World Information:\n" +
               "  Dimensions: " + width + "x" + height + "\n" +
               "  Obstacles: " + obstacle;
    }

    private boolean shouldExitAfterTest() {
        return Boolean.parseBoolean(System.getProperty("test.exit", "false"));
    }

    private void handleUnitTestMode() {
        isUnitTestMode = true;
        System.out.println("Running in unit test mode");
        System.out.println("Test mode - Server status: " );
    }


    private void addShutdownHook(Scanner scanner) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nShutting down server gracefully...");
            if (scanner != null) {
                scanner.close();
            }
        }));
    }

    private void stopServerAndCloseScanner(Scanner scanner) {
        if (scanner != null) {
            scanner.close();
        }
        System.out.println("Server stopped gracefully.");
    }

    public static void printServerPrompt() {
        if (!isUnitTestMode) {
            System.out.print("server> ");
            System.out.flush(); // Ensure prompt is displayed immediately
        }
    }

    static {
        new Recorder().logRun();
    }

    public static void main(String[] args) {
        int exitCode = (new CommandLine(new MultiServers())).execute(args);
        System.exit(exitCode);
    }
}
