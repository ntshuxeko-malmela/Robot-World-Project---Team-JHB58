package za.co.wethinkcode.robots.server;

import picocli.CommandLine;
import za.co.wethinkcode.flow.Recorder;
import za.co.wethinkcode.robots.config.Config;
import za.co.wethinkcode.robots.maze.Maze;
import za.co.wethinkcode.robots.obstacle.ObstacleType;
import za.co.wethinkcode.robots.world.World;
import java.io.*;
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

    public static MultiServerEngine getServer() {
        return server;
    }


    @CommandLine.Option(names = {"-p", "--port"}, description = "port number to connect to", required = true, defaultValue = "5000")
    private int port;

    @CommandLine.Option(names = {"-s", "--size"}, description = "world size", required = true, defaultValue = "1")
    private int size;

    @CommandLine.Option(names = {"-o", "--obstacle"}, description = "position of obstacle in the world or none", defaultValue = "none")
    private String obstacle;

    @CommandLine.Option(names = {"-pi", "--pits"}, description = "position pits or none")
    private String pits;

    public int getPort() {
        return port;
    }

    public int getSize() {
        return size;
    }

    public String getObstacle() {
        return obstacle;
    }

    public String getPits() {
        return pits;
    }

    @Override
    public void run() {
        ObstacleType type = ObstacleType.MOUNTAIN;
        Maze maze = new Maze(" ");

        Config.loadConfig("config.properties");

        World worldInstance = WorldInstanceHelper.createInstance(this, maze, type);
        server = new MultiServerEngine(worldInstance);

        if (!ServerStartupHelper.startServer(server, port)) {
            return;
        }

        if (TestEnvironmentHelper.shouldExitAfterAcceptanceTest()) {
            ServerShutdownHelper.shutdownServer(server);
            return;
        }

        if (System.console() == null) {
            UnitTestModeHandler.handleUnitTestMode(server, () -> isUnitTestMode = true);
            return;
        }

        Scanner scanner = new Scanner(System.in);
        ServerShutdownHelper.addShutdownHook(server, scanner);

        ServerCommandHandler.handleCommands(scanner, worldInstance, server);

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
}

