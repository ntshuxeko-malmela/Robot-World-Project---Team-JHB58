package za.co.wethinkcode.robots.infrastructure.server;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.services.MultiServerEngine;

public class ServerEventNotifier implements IRobotEventNotifier {
    private final MultiServerEngine server;

    public ServerEventNotifier(MultiServerEngine server) {
        this.server = server;
    }

    @Override
    public void notifyEvent(String robotName, JsonObject event) {
        try {
            server.broadcastMessage(event.toString());
        } catch (Exception e) {
            System.err.println("Error broadcasting event: " + e.getMessage());
        }
    }
}
