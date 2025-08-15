package za.co.wethinkcode.robots.infrastructure.server;

import za.co.wethinkcode.robots.application.services.MultiServerEngine;
import za.co.wethinkcode.robots.presentation.server.ServerErrorHandler;

import java.io.IOException;

public class NetworkServerManager {
    private final MultiServerEngine server;

    public NetworkServerManager(MultiServerEngine server) {
        this.server = server;
    }

    public boolean start(int port) {
        return ServerStartupHelper.startServer(server, port);
    }

    public void shutdown() {
        ServerShutdownHelper.shutdownServer(server);
    }

    public void broadcastMessage(String message) {
        server.broadcastMessage(message);
    }

    public boolean isClosed() {
        return server.isClosed();
    }
}