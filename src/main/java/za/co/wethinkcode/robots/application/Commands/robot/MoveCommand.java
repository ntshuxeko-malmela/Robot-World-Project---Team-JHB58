package za.co.wethinkcode.robots.application.Commands.robot;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.domain.world.World;

import static za.co.wethinkcode.robots.domain.model.UpdateResponse.*;

/**
 * Command to move a robot forward or backward in the world.
 * <p>
 * This command uses a singleton pattern. Each time getInstance() is called,
 * the same instance is returned, but with updated direction and steps.
 */
public class MoveCommand extends Command {

    // Singleton instance of MoveCommand
    private static final MoveCommand instance = new MoveCommand("move");

    /**
     * Constructs a new MoveCommand with the specified name.
     *
     * @param name The name of the command (move)
     */
    private MoveCommand(String name) {
        super(name);
    }

    /**
     * Gets the singleton instance of MoveCommand, configured with the given direction and steps.
     *
     * @param direction The direction to move (forward or backward)
     * @param steps     The number of steps to move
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
            // Validate input
            if (getArgument() == null || getArgument().isEmpty()) {
                response.addProperty("result", "ERROR");
                data.addProperty("message", "please enter a valid number of steps");
                response.add("data", data);
                return response;
            }

            int steps = Integer.parseInt(getArgument());

            if (steps <= 0) {
                response.addProperty("result", "ERROR");
                data.addProperty("message", "please enter a positive number of steps");
                response.add("data", data);
                return response;
            }

            // Determine movement direction
            int movement = "forward".equalsIgnoreCase(getName()) ? steps : -steps;

            // Update world position
            var updateResponse = world.updatePosition(movement);

            // Always return OK for valid moves
            response.addProperty("result", "OK");

            // Map the UpdateResponse to the expected messages
            switch (updateResponse) {
                case SUCCESS -> data.addProperty("message", "Done");
                case FAILURE_OBSTRUCTED -> data.addProperty("message", "Obstructed");
                case FAILURE_OUT_OF_BOUNDS -> data.addProperty("message", "DIED: fell out of bounds");
                case DIED_FELL_IN_PIT -> data.addProperty("message", "DIED : fell in a bottomless pit");
                default -> data.addProperty("message", "Unknown response");
            }

            response.add("data", data);
            return response;

        } catch (NumberFormatException e) {
            // Handle invalid number format
            response.addProperty("result", "ERROR");
            data.addProperty("message", "please enter a valid number of steps");
            response.add("data", data);
            return response;
        }
    }
}
