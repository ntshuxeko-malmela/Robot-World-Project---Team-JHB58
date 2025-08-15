package za.co.wethinkcode.robots.presentation.server.console;

import picocli.CommandLine;
import za.co.wethinkcode.flow.Recorder;
import za.co.wethinkcode.robots.application.services.MultiServerEngine;
import za.co.wethinkcode.robots.application.services.Server;
import za.co.wethinkcode.robots.application.services.WorldInstanceHelper;
import za.co.wethinkcode.robots.domain.maze.Maze;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.infrastructure.config.Config;
import za.co.wethinkcode.robots.infrastructure.server.*;
import za.co.wethinkcode.robots.presentation.server.ServerCommandHandler;
import za.co.wethinkcode.robots.presentation.server.ServerPromptHelper;

import java.sql.SQLException;
import java.util.Scanner;
import java.util.concurrent.ConcurrentHashMap;


@CommandLine.Command(name="Multi-server",
        mixinStandardHelpOptions = true,
        version="1.0",
        description = "command line server inputs")

/**
 * MultiServers class to handle multiple client connections and server commands.
 */
public class MultiServers implements Runnable {
    public static final ConcurrentHashMap<String, Server> clientHandlerMap = new ConcurrentHashMap<>();

    private static MultiServerEngine server;
    private static boolean isUnitTestMode = false;
    private static MultiServers servers;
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
        ObstacleType type = ObstacleType.MOUNTAIN;

        loadConfigAndOverride();

        Maze maze = createMazeWithObstacle();

        worldInstance = createWorldInstance(maze);
        server = new MultiServerEngine(worldInstance);

        if (!startServerOnPort()) {
            return;
        }

        if (shouldExitAfterAcceptanceTest()) {
            shutdownServer();
            return;
        }

        if (isConsoleUnavailable()) {
            handleUnitTestMode();
            return;
        }

        Scanner scanner = new Scanner(System.in);
        addShutdownHook(scanner);

        handleServerCommands(scanner);

        shutdownServerAndScanner(scanner);
    }

    private void loadConfigAndOverride() {
        Config.loadConfig("config.properties");
        ConfigOverrideHelper.OverRideConfigProperties(this);
    }

    private Maze createMazeWithObstacle() {
        Maze maze = new Maze(" ");
        if (obstacle != null && !obstacle.equalsIgnoreCase("none")) {
            try {
                maze.addObstacle(obstacle);
            } catch (Exception e) {
                System.out.println("Failed to add obstacle: " + e.getMessage());
            }
        }
        return maze;
    }

    private World createWorldInstance(Maze maze) {
        return new World(false, width, height, maze);
    }

    private boolean startServerOnPort() {
        return ServerStartupHelper.startServer(server, port);
    }

    private boolean shouldExitAfterAcceptanceTest() {
        return TestEnvironmentHelper.shouldExitAfterAcceptanceTest();
    }

    private void shutdownServer() {
        ServerShutdownHelper.shutdownServer(server);
    }

    private boolean isConsoleUnavailable() {
        return System.console() == null;
    }

    private void handleUnitTestMode() {
        UnitTestModeHandler.handleUnitTestMode(server, () -> isUnitTestMode = true);
    }

    private void addShutdownHook(Scanner scanner) {
        ServerShutdownHelper.addShutdownHook(server, scanner);
    }

    private void handleServerCommands(Scanner scanner) {
        try {
            ServerCommandHandler.handleCommands(scanner, worldInstance, server, this);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void shutdownServerAndScanner(Scanner scanner) {
        ServerShutdownHelper.shutdownServerAndCloseScanner(server, scanner);
    }


    static {
        new Recorder().logRun();
    }

    public static void printServerPrompt() {
        ServerPromptHelper.printPrompt(isUnitTestMode);
    }


    public static void main(String[] args) {
        int exitCode = (new CommandLine(new MultiServers())).execute(args);
        System.exit(exitCode);
    }

    public static void setWorldInstance(World worldInstance) {
        MultiServers.worldInstance = worldInstance;
    }

    public static World getWorldInstance(){
        return worldInstance;
    }
}
