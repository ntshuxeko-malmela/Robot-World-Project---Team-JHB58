package za.co.wethinkcode.robots.application.Commands.robot;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.domain.world.World;

/**
 * Command to move a robot forward or backward in the world.
 */
public class MoveCommand extends Command {
    private static final MoveCommand instance = new MoveCommand("move");

    /**
     * Constructs a new MoveCommand with the specified name.
     *
     * @param name The name of the command (forward or back)
     */
    private MoveCommand(String name) {
        super(name);
    }

    /**
     * Gets the singleton instance of MoveCommand, configured with the given direction and steps.
     *
     * @param direction The direction to move (forward or back)
     * @param steps The number of steps to move
     * @return The singleton instance of MoveCommand
     */
    public static Command getInstance(String direction, String steps) {
        instance.setName(direction);
        instance.setArgument(steps);
        return instance;
    }

    /**
     * Executes the move command to move the robot in the specified direction.
     *
     * @param world The world in which the command is executed
     * @return A JsonObject containing the result of the command execution
     */
    @Override
    public JsonObject execute(World world) {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();
        try {
            int steps = Integer.parseInt(getArgument());
            boolean success = "forward".equals(getName()) ?
                    world.moveRobotForward(steps) : world.moveRobotBack(steps);
            response.addProperty("result", success ? "OK" : "ERROR");
            data.addProperty("message", success ? "Moved " + getName() + " " + steps + " steps" :
                    "Failed to move: obstacle or boundary");
            response.add("data", data);
        } catch (NumberFormatException e) {
            response.addProperty("result", "ERROR");
            data.addProperty("message", "Invalid steps: " + e.getMessage());
            response.add("data", data);
        }
        return response;
    }
}