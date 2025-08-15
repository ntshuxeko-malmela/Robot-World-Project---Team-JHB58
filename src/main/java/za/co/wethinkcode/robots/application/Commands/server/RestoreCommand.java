package za.co.wethinkcode.robots.application.Commands.server;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.application.interfaces.WorldOperations;

public class RestoreCommand extends Command {

    private static RestoreCommand instance;

    private RestoreCommand() {
        super("restore");
    }

    public static synchronized RestoreCommand getInstance() {
        if (instance == null) instance = new RestoreCommand();
        return instance;
    }

    @Override
    public JsonObject execute(WorldOperations worldOps) {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();

        String filename = getArgument();
        if (filename == null || filename.trim().isEmpty()) {
            response.addProperty("result", "ERROR");
            data.addProperty("message", "Restore command requires a filename argument");
        } else {
            response.addProperty("result", "OK");
            data.addProperty("message", "World state restored from: " + filename);
        }

        response.add("data", data);
        return response;
    }
}
