package za.co.wethinkcode.robots.application.services;

import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.infrastructure.server.NetworkServerManager;
import za.co.wethinkcode.robots.presentation.server.ServerCommandHandler;

import java.io.IOException;

/**
 * Manages the overall server engine, coordinating network and command handling.
 */
public class MultiServerEngine {
    private World world;
    private final ServerCommandHandler commandHandler;
    private NetworkServerManager networkManager;

    public MultiServerEngine(World world, ServerCommandHandler commandHandler) {
        this.world = world;
        this.commandHandler = commandHandler;
    }

    public void start(int port) throws IOException {
        networkManager = new NetworkServerManager(world, commandHandler);
        networkManager.start();
    }

    public void shutdown() throws IOException {
        if (networkManager != null) {
            networkManager.stop();
        }
    }

    public boolean isClosed() {
        return networkManager != null && networkManager.getServerSocket().isClosed();
    }

    public World getWorld() {
        return world;
    }

    public void setWorld(World world) {
        this.world = world;
    }
}