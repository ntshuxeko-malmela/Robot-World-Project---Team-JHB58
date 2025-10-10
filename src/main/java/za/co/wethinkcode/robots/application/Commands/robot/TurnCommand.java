package za.co.wethinkcode.robots.application.Commands.robot;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.domain.world.World;

/**
 * Command to turn a robot left or right in the world.
 */
public class TurnCommand extends Command {
    private static final TurnCommand instance = new TurnCommand("turn");

    /**
     * Constructs a new TurnCommand with the specified name.
     *
     * @param name The name of the command
     */
    private TurnCommand(String name) {
        super(name);
    }

    /**
     * Gets the singleton instance of TurnCommand, configured with the given direction.
     *
     * @param direction The direction to turn (left or right)
     * @return The singleton instance of TurnCommand
     */
    public static Command getInstance(String direction) {
        instance.setArgument(direction);
        return instance;
    }

    /**
     * Executes the turn command to rotate the robot.
     *
     * @param world The world in which the command is executed
     * @return A JsonObject containing the result of the command execution
     */
    @Override
    public JsonObject execute(World world) {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();
        try {
            boolean success = "left".equalsIgnoreCase(getArgument()) ?
                    world.turnRobotLeft() : world.turnRobotRight();
            response.addProperty("result", success ? "OK" : "ERROR");
            data.addProperty("message", success ? "Turned " + getArgument() : "Failed to turn");
            response.add("data", data);
        } catch (Exception e) {
            response.addProperty("result", "ERROR");
            data.addProperty("message", "Invalid turn direction: " + e.getMessage());
            response.add("data", data);
        }
        return response;
    }
}