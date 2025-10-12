package za.co.wethinkcode.robots.application.Commands.robot;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.domain.robot.Robot;

/**
 * The {@code StateCommand} retrieves and reports the current state of the active robot
 * within the world. It uses the robot's {@link Robot#state()} method to construct a JSON
 * representation containing position, direction, shields, shots, and operational status.
 *
 * <p>This class follows the Singleton design pattern to ensure that only one
 * instance of the StateCommand exists throughout the application.
 */
public class StateCommand extends Command {
    private static final StateCommand instance = new StateCommand("state");

    /**
     * Private constructor for singleton initialization.
     *
     * @param name the name of the command
     */
    private StateCommand(String name) {
        super(name);
    }

    /**
     * Gets the single {@code StateCommand} instance.
     *
     * @return the singleton instance
     */
    public static Command getInstance() {
        return instance;
    }

    /**
     * Executes the {@code state} command by returning the JSON representation
     * of the currently active robot.
     *
     * <p>If no robot is active, an error response is returned instead.
     *
     * @param world the game world in which this command executes
     * @return a JSON response containing the result and robot state if available
     */
    @Override
    public JsonObject execute(World world) {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();

        // Retrieve the active robot in the world
        Robot currentRobot = world.getCurrentRobot();

        if (currentRobot == null) {
            // Handle case when no robot is active
            response.addProperty("result", "ERROR");
            data.addProperty("message", "No active robot. Cannot get state.");
            response.add("data", data);
            return response;
        }

        // Use Robot.state() JSON structure directly
        JsonObject robotState = currentRobot.state();

        response.addProperty("result", "OK");
        data.addProperty("message", "Current robot state");
        response.add("data", data);
        response.add("state", robotState);

        return response;
    }
}
