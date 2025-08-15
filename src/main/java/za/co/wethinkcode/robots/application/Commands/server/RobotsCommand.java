package za.co.wethinkcode.robots.application.Commands.server;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.application.interfaces.WorldOperations;

/**
 * The Robots class represents a command to list the robots in the world.
 * It extends the Command class and implements the execute method to perform the listing action.
 */
public class RobotsCommand extends Command {

    private static RobotsCommand instance;

    /**
     * Private constructor for RobotsCommand.
     * Sets the command name to "robots".
     */
    RobotsCommand() {
        super("robots");
    }

    /**
     * Gets the singleton instance of RobotsCommand.
     * 
     * @return The singleton instance of RobotsCommand
     */
    public static synchronized RobotsCommand getInstance() {
        if (instance == null) {
            instance = new RobotsCommand();
        }
        return instance;
    }

    @Override
    public JsonObject execute(WorldOperations worldOps) {
        return worldOps.getAllRobots();
    }
}
