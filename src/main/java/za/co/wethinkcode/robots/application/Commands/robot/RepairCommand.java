package za.co.wethinkcode.robots.application.Commands.robot;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.application.interfaces.WorldOperations;

/**
 * The RepairCommand class represents a command to repair a robot's shields.
 * It extends the Command class and implements the execute method to perform the repair action.
 */
public class RepairCommand extends Command {

    private static RepairCommand instance;

    /**
     * Private constructor for RepairCommand.
     * Sets the command name to "repair".
     */
    private RepairCommand() {
        super("repair");
    }

    /**
     * Gets the singleton instance of RepairCommand.
     * 
     * @return The singleton instance of RepairCommand
     */
    public static synchronized RepairCommand getInstance() {
        if (instance == null) {
            instance = new RepairCommand();
        }
        return instance;
    }

    /**
     * Executes the repair command in the given world.
     * It repairs the robot's shields and returns the result.
     *
     * @param worldOps the world operations interface to execute the command
     * @return a JsonObject containing the result of the repair command
     */
    @Override
    public JsonObject execute(WorldOperations worldOps) {
        return worldOps.executeRobotCommand(null, "repair");
    }
}
