package za.co.wethinkcode.robots.infrastructure.server;

import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.presentation.server.ServerCommandHandler;
import za.co.wethinkcode.robots.presentation.server.console.MultiServers;
import za.co.wethinkcode.robots.infrastructure.config.Config;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Manages the network server, accepting client connections and delegating to ClientConnectionManager.
 */
public class NetworkServerManager {
    private final World world;
    private final ServerCommandHandler commandHandler;
    private final ServerEventNotifier eventNotifier;
    private final ServerSocket serverSocket;
    private final ExecutorService executorService;
    private volatile boolean running;

    public NetworkServerManager(World world, ServerCommandHandler commandHandler) throws IOException {
        this.world = world;
        this.commandHandler = commandHandler;
        this.eventNotifier = new ServerEventNotifier(world);
        this.serverSocket = new ServerSocket(Config.PORT);
        this.executorService = Executors.newFixedThreadPool(10); // Adjustable thread pool size
        this.running = true;
    }

    /**
     * Starts the server, accepting client connections.
     */
    public void start() {
        try {
            while (running) {
                Socket clientSocket = serverSocket.accept();
                ClientConnectionManager clientManager = new ClientConnectionManager(clientSocket, world, commandHandler, eventNotifier);
                executorService.submit(clientManager);
            }
        } catch (IOException e) {
            if (running) {
                System.err.println("Server error: " + e.getMessage());
            }
        }
    }

    /**
     * Stops the server and closes resources.
     */
    public void stop() {
        running = false;
        try {
            serverSocket.close();
            executorService.shutdown();
        } catch (IOException e) {
            System.err.println("Error closing server: " + e.getMessage());
        }
    }
}