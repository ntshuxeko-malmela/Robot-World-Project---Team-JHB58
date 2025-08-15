package za.co.wethinkcode.robots.application.Commands.robot;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.application.interfaces.WorldOperations;

/**
 * Handles the "state" command.
 * This command doesn't modify the world state but signals that the current
 * robot's state information should be included in the response.
 * The actual state data is typically added by the calling handler method.
 */
public class StateCommand extends Command {

    private static StateCommand instance;

    /**
     * Private constructor for StateCommand.
     * Sets the command name to "state".
     */
    public StateCommand() {
        super("state");
    }

    /**
     * Gets the singleton instance of StateCommand.
     * 
     * @return The singleton instance of StateCommand
     */
    public static synchronized StateCommand getInstance() {
        if (instance == null) {
            instance = new StateCommand();
        }
        return instance;
    }

    /**
     * Executes the state command.
     * Checks if a current robot context exists and returns a basic success
     * or error JSON response. The detailed state is added later by the caller.
     *
     * @param worldOps The WorldOperations object, used here to get the robot state.
     * @return A JsonObject indicating success or failure (if no robot is active).
     */
    @Override
    public JsonObject execute(WorldOperations worldOps) {
        return worldOps.getRobotState(null);
    }
}
