package za.co.wethinkcode.robots.application.Commands.robot;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;

/**
 * Command to turn a robot left or right in the world.
 * <p>
 * This class extends the abstract {@link Command} class and allows a robot to
 * change its facing direction by turning left or right. It follows the
 * Singleton design pattern to ensure only one instance of the command exists
 * during execution.
 */
public class TurnCommand extends Command {
    /**
     * The singleton instance of this command.
     */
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
     * <p>
     * This method also removes unnecessary quotes and whitespace from the argument
     * to ensure consistent command execution.
     *
     * @param direction The direction to turn (left or right)
     * @return The singleton instance of TurnCommand
     */
    public static Command getInstance(String direction) {
        instance.setArgument(direction != null ? direction.replaceAll("\"", "").trim() : null);
        return instance;
    }

    /**
     * Executes the turn command to rotate the current robot.
     * <p>
     * This method retrieves the current robot from the world and updates its direction
     * based on the provided argument ("left" or "right"). It returns a structured JSON
     * response indicating whether the command was executed successfully or failed.
     *
     * <p><b>JSON Response Example:</b></p>
     * <pre>
     * {
     *   "result": "OK",
     *   "data": { "message": "Done" }
     * }
     * </pre>
     *
     * @param world The world in which the command is executed
     * @return A JsonObject containing the result of the command execution
     * @throws NullPointerException if the current robot is null
     */
    @Override
    public JsonObject execute(World world) {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();

        // Extract and normalize the direction argument
        String dir = getArgument();

        // Validate that direction is either "left" or "right"
        boolean isValidDirection = "left".equalsIgnoreCase(dir) || "right".equalsIgnoreCase(dir);
        if (dir == null || dir.trim().isEmpty() || !isValidDirection) {
            response.addProperty("result", "ERROR");
            data.addProperty("message", "Invalid command: Invalid turn direction");
            response.add("data", data);
            return response;
        }

        // Retrieve the current robot from the world
        Robot robot = world.getCurrentRobot();
        if (robot == null) {
            throw new NullPointerException("Current robot is null");
        }

        // Update the robot's direction based on the turn argument
        if ("left".equalsIgnoreCase(dir)) {
            robot.updateDirection(false); // Turn left
        } else {
            robot.updateDirection(true);  // Turn right
        }

        // Build success response JSON
        response.addProperty("result", "OK");
        data.addProperty("message", "Done");
        response.add("data", data);
        return response;
    }
}
