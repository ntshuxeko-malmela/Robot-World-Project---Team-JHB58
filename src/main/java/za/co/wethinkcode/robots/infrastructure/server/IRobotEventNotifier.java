package za.co.wethinkcode.robots.infrastructure.server;

import com.google.gson.JsonObject;

public interface IRobotEventNotifier {
    void notifyEvent(String robotName, JsonObject event);
}

