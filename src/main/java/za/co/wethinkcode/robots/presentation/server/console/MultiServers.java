package za.co.wethinkcode.robots.presentation.server.console;

import picocli.CommandLine;
import za.co.wethinkcode.flow.Recorder;
import za.co.wethinkcode.robots.application.services.MultiServerEngine;
import za.co.wethinkcode.robots.domain.config.WorldConfig;
import za.co.wethinkcode.robots.domain.config.WorldInstanceHelper;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.infrastructure.config.Config;
import za.co.wethinkcode.robots.infrastructure.server.*;
import za.co.wethinkcode.robots.presentation.server.RobotCommandHandler;
import za.co.wethinkcode.robots.presentation.server.ServerCommandHandler;
import za.co.wethinkcode.robots.presentation.server.ServerPromptHelper;

import java.util.Scanner;

@CommandLine.Command(name="Multi-server",
        mixinStandardHelpOptions = true,
        version="1.0",
        description = "command line server inputs")
public class MultiServers implements Runnable {
    private static MultiServerEngine server;
    private static boolean isUnitTestMode = false;
    private static World worldInstance;
    private static NetworkServerManager serverManager;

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

    public boolean isUnitTestMode() {
        return isUnitTestMode;
    }

    @Override
    public void run() {
        ConfigOverrideHelper.OverRideConfigProperties(this);
        WorldConfig worldConfig = WorldInstanceHelper.createWorldConfig(obstacle);
        worldInstance = new World(obstacle, Config.HEIGHT, Config.WIDTH);

        System.out.println("=== Multi-Server Robot World ===");
        System.out.println("Server Configuration:");
        System.out.println("  Port: " + port);
        System.out.println("  World Size: " + Config.WIDTH + "x" + Config.HEIGHT);
        System.out.println("  World Config: " + worldConfig.toString());
        System.out.println("================================");

        if (TestEnvironmentHelper.shouldExitAfterAcceptanceTest()) {
            System.out.println("Exiting after test mode");
            return;
        }

        server = new MultiServerEngine(new RobotCommandHandler(worldInstance));
        serverManager = new NetworkServerManager(server);
        if (!serverManager.start(port)) {
            System.err.println("Failed to start server");
            return;
        }

        ServerEventNotifier notifier = new ServerEventNotifier(server);

        if (System.console() == null) {
            UnitTestModeHandler.handleUnitTestMode(server, () -> isUnitTestMode = true);
            return;
        }

        Scanner scanner = new Scanner(System.in);
        ServerShutdownHelper.addShutdownHook(server, scanner);

        try {
            ServerCommandHandler commandHandler = new ServerCommandHandler(worldInstance, server, this);
            commandHandler.handleCommands(scanner);
        } catch (Exception e) {
            System.err.println("Error handling server commands: " + e.getMessage());
        } finally {
            ServerShutdownHelper.shutdownServerAndCloseScanner(server, scanner);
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