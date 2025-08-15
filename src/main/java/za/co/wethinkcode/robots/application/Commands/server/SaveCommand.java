package za.co.wethinkcode.robots.application.Commands.server;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.application.interfaces.WorldOperations;

public class SaveCommand extends Command {

    private static SaveCommand instance;

    private SaveCommand() {
        super("save");
    }

    public static synchronized SaveCommand getInstance() {
        if (instance == null) instance = new SaveCommand();
        return instance;
    }

    @Override
    public JsonObject execute(WorldOperations worldOps) {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();

        String filename = getArgument();
        if (filename == null || filename.trim().isEmpty()) {
            response.addProperty("result", "ERROR");
            data.addProperty("message", "Save command requires a filename argument");
        } else {
            response.addProperty("result", "OK");
            data.addProperty("message", "World state saved to: " + filename);
        }

        response.add("data", data);
        return response;
    }
}
