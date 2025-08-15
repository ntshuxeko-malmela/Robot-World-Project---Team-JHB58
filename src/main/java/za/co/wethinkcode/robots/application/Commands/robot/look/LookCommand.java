package za.co.wethinkcode.robots.application.Commands.robot.look;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.application.interfaces.WorldOperations;


/**
 * Handles the "look" command.
 * Determines visible objects around the current robot up to the configured visibility range,
 * considering obstacle types for line of sight. Reports all seen objects.
 */
public class LookCommand extends Command {

    private static LookCommand instance;

    /**
     * Constructs a LookCommand, setting the command name to "look".
     */
    public LookCommand() {
        super("look");
    }


    /**
     * Gets the singleton instance of LookCommand.
     *
     * @return The singleton instance of LookCommand
     */
    public static synchronized LookCommand getInstance() {
        if (instance == null) {
            instance = new LookCommand();
        }
        return instance;
    }

    /**
     * Executes the look command for the current robot.
     * Scans surroundings, respecting visibility limits and obstacle types,
     * and returns a JSON response with all seen objects.
     *
     * @param worldOps The world operations interface for executing robot commands.
     * @return A JsonObject detailing seen objects or an error if the look cannot be performed.
     */
    @Override
    public JsonObject execute(WorldOperations worldOps) {
        return worldOps.executeRobotCommand(null, "look");
    }
}
