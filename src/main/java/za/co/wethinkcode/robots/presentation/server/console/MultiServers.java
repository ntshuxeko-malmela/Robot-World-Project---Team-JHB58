package za.co.wethinkcode.robots.presentation.server.console;

import picocli.CommandLine;
import za.co.wethinkcode.flow.Recorder;
import za.co.wethinkcode.robots.application.services.MultiServerEngine;
import za.co.wethinkcode.robots.domain.config.WorldConfig;
import za.co.wethinkcode.robots.domain.config.WorldInstanceHelper;
import za.co.wethinkcode.robots.domain.maze.Maze;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.domain.services.ServerCommandDomainService;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.infrastructure.config.Config;
import za.co.wethinkcode.robots.infrastructure.server.*;
import za.co.wethinkcode.robots.presentation.server.ServerCommandHandler;
import za.co.wethinkcode.robots.presentation.server.ServerPromptHelper;

import java.sql.SQLException;
import java.util.Scanner;


@CommandLine.Command(name="Multi-server",
        mixinStandardHelpOptions = true,
        version="1.0",
        description = "command line server inputs")

/**
 * MultiServers class to handle multiple client connections and server commands.
 */
public class MultiServers implements Runnable {
    private static MultiServerEngine server;
    private static boolean isUnitTestMode = false;
    public static MultiServerEngine getServer() {
        return server;
    }
    private static World worldInstance;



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



    @Override
    public void run() {
        WorldConfig worldConfig = WorldInstanceHelper.createWorldConfig(obstacle);

        System.out.println("=== Multi-Server Robot World ===");
        System.out.println("Server Configuration:");
        System.out.println("  Port: " + port);
        System.out.println("  World Size: " + width + "x" + height);
        System.out.println("  World Config: " + worldConfig.toString());
        System.out.println("================================");

        if (shouldExitAfterTest()) {
            System.out.println("Exiting after test mode");
            return;
        }

        if (System.console() == null) {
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

    private void handleServerCommands(Scanner scanner) {
        ServerCommandDomainService commandService = new ServerCommandDomainService(port, width, height, obstacle);
        System.out.println("Server started successfully. Type 'help' for commands or 'quit' to exit.");

        while (true) {
            printServerPrompt();
            String input = scanner.nextLine().trim();

            if ("quit".equalsIgnoreCase(input)) {
                System.out.println("Shutting down server...");
                break;
            } else {
                String response = commandService.processCommand(input);
                System.out.println(response);
            }
        }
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

