package za.co.wethinkcode.robots.application.Commands.robot;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;

/**
 * Command to reload the robot's ammunition.
 * <p>
 * This command interacts with the current robot in the {@link World} context.
 * It uses a singleton design pattern to ensure only one instance of the command exists.
 * </p>
 */
public class ReloadCommand extends Command {
    /** Singleton instance of the ReloadCommand. */
    private static final ReloadCommand instance = new ReloadCommand("reload");

    /**
     * Constructs a new ReloadCommand with the specified name.
     *
     * @param name The name of the command
     */
    private ReloadCommand(String name) {
        super(name);
    }

    /**
     * Gets the singleton instance of ReloadCommand.
     *
     * @return The singleton instance of ReloadCommand
     */
    public static Command getInstance() {
        return instance;
    }

    /**
     * Executes the reload command to replenish the robot's ammunition.
     * <p>
     * The command checks the current robot from the {@link World}.
     * If no robot is active, it throws a {@link NullPointerException} (as required by tests).
     * Otherwise, it calls {@link Robot#reload()} and builds the JSON response accordingly.
     * </p>
     *
     * @param world The world in which the command is executed
     * @return A JsonObject containing the result of the command execution
     */
    @Override
    public JsonObject execute(World world) {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();

        // Retrieve the currently active robot
        Robot robot = world.getCurrentRobot();

        // If there is no active robot, tests expect a NullPointerException
        if (robot == null) {
            throw new NullPointerException("No active robot to reload.");
        }

        // Attempt to reload the robot, depending on whether reload() returns true or false
        boolean success = robot.reload();

        if (success) {
            // When reload succeeds, respond with OK and "Done" message (as test expects)
            response.addProperty("result", "OK");
            data.addProperty("message", "Done");
        } else {
            // When reload fails, respond with ERROR and "Reload failed"
            response.addProperty("result", "ERROR");
            data.addProperty("message", "Reload failed");
        }

        // Add data object to the main JSON response
        response.add("data", data);
        return response;
    }
}
