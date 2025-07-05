package za.co.wethinkcode.robots.server;

import za.co.wethinkcode.flow.Recorder;
import za.co.wethinkcode.robots.config.Config;
import za.co.wethinkcode.robots.world.World;
import java.io.*;
import java.util.Scanner;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MultiServers class to handle multiple client connections and server commands.
 */
public class MultiServers {
    public static final ConcurrentHashMap<String, Server> clientHandlerMap = new ConcurrentHashMap<>();

    private static MultiServerEngine server;
    private static boolean isUnitTestMode = false;

    public static MultiServerEngine getServer() {
        return server;
    }
    public static void main(String[] args) {
        Config.loadConfig("config.properties");
        World worldInstance = WorldInstanceHelper.createInstance(args);
        server = new MultiServerEngine(worldInstance);

        int port = PortConfigurationHelper.determinePort(args);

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
}
