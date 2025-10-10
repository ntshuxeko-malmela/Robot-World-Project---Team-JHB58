package za.co.wethinkcode.robots.infrastructure.server;

import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.infrastructure.config.Config;
import za.co.wethinkcode.robots.presentation.server.ServerCommandHandler;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Manages the network server, accepting client connections and delegating handling
 * to ClientConnectionManager for processing.
 */
public class NetworkServerManager {

    /** The world instance that the server operates on. */
    private final World world;

    /** Handler for server commands from clients. */
    private final ServerCommandHandler commandHandler;

    /** Notifies clients about server/world events. */
    private final ServerEventNotifier eventNotifier;

    /** The server socket that listens for incoming client connections. */
    private final ServerSocket serverSocket;

    /** Executor service to manage client connection threads. */
    private final ExecutorService executorService;

    /** Flag to indicate if the server is running. */
    private volatile boolean running;

    /**
     * Constructs a NetworkServerManager with the given world and command handler.
     *
     * @param world The World instance to manage.
     * @param commandHandler The ServerCommandHandler to process client commands.
     * @throws IOException If the server socket cannot be created.
     */
    public NetworkServerManager(World world, ServerCommandHandler commandHandler) throws IOException {
        this.world = world;
        this.commandHandler = commandHandler;
        this.eventNotifier = new ServerEventNotifier(world);
        this.serverSocket = new ServerSocket(Config.PORT);
        this.executorService = Executors.newFixedThreadPool(10); // Adjustable thread pool size
        this.running = true;
    }

    /**
     * Starts the server to accept incoming client connections.
     * Each client connection is handled in a separate thread using the executor service.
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
     * Stops the server, closes the server socket, and shuts down the executor service.
     * Ensures that no new client connections are accepted after stopping.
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

    public World getWorld() {
        return world;
    }

    public ServerCommandHandler getCommandHandler() {
        return commandHandler;
    }

    public ServerEventNotifier getEventNotifier() {
        return eventNotifier;
    }

    public ServerSocket getServerSocket() {
        return serverSocket;
    }

    public ExecutorService getExecutorService() {
        return executorService;
    }

    public boolean isRunning() {
        return running;
    }

    public void setRunning(boolean running) {
        this.running = running;
    }
}