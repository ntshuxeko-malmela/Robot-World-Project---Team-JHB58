package za.co.wethinkcode.robots.infrastructure.server;

import com.google.gson.JsonObject;

public interface ServerCommandProcessor {
    JsonObject processCommand(JsonObject request, String robotname);
}
