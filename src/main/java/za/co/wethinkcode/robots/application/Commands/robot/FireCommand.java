package za.co.wethinkcode.robots.application.Commands.robot;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.application.interfaces.WorldOperations;

public class FireCommand extends Command {

    private static FireCommand instance;

    private FireCommand() {
        super("fire");
    }

    public static synchronized FireCommand getInstance() {
        if (instance == null) instance = new FireCommand();
        return instance;
    }

    @Override
    public JsonObject execute(WorldOperations worldOps) {
        // Use WorldOperations interface instead of direct domain access
        return worldOps.executeRobotCommand(null, "fire");
    }
}
