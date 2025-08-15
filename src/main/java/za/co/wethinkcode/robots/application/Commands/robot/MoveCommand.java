package za.co.wethinkcode.robots.application.Commands.robot;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.application.interfaces.WorldOperations;

/**
 * The Move class represents a command to move the robot in a specified direction.
 * It extends the Command class and implements the execute method to perform the move action.
 * This class provides a factory method to create instances for forward and back commands.
 */
public class MoveCommand extends Command {

    private static MoveCommand instance;

    /**
     * Private constructor to create a Move command with a name and an argument.
     *
     * @param name the name of the command
     * @param argument the argument for the command
     */
    private MoveCommand(String name, String argument) {
        super(name, argument);
    }

    /**
     * Factory method that creates a new instance of MoveCommand for the specified direction with the given steps.
     * 
     * @param name the direction ("forward", "back", or "backward")
     * @param steps the number of steps to move
     * @return A new instance of MoveCommand configured for the specified direction and steps
     * @throws IllegalArgumentException if the direction is not "forward", "back", or "backward"
     */
    public static synchronized MoveCommand getInstance(String name, String steps) {
        if (instance == null) {
            if ("forward".equalsIgnoreCase(name) || "back".equalsIgnoreCase(name) || "backward".equalsIgnoreCase(name)) {
                setInstance(new MoveCommand(name.toLowerCase(), steps));
            } else {
                throw new IllegalArgumentException("Invalid move direction: " + name);
            }
        }
        instance.setName(name.toLowerCase());
        instance.setArgument(steps);
        return instance;
    }

    public static void setInstance(MoveCommand instance) {
        MoveCommand.instance = instance;
    }

    /**
     * Executes the move command, which changes the position of the robot in the world.
     * The direction and number of steps are determined by the command's name and argument.
     *
     * @param worldOps the world operations interface to execute the command
     * @return a JsonObject containing the result of the command execution
     */
    @Override
    public JsonObject execute(WorldOperations worldOps) {
        return worldOps.executeRobotCommand(null, "forward");
    }
}
