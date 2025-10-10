package za.co.wethinkcode.robots.application.Commands.robot;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;

/**
 * Command to launch a new robot in the world.
 */
public class LaunchCommand extends Command {
    private static final LaunchCommand instance = new LaunchCommand("launch");

    /**
     * Constructs a new LaunchCommand with the specified name.
     *
     * @param name The name of the command
     */
    private LaunchCommand(String name) {
        super(name);
    }

    /**
     * Gets the singleton instance of LaunchCommand, configured with the given parameters.
     *
     * @param robotName The name of the robot to launch
     * @param args The arguments for launching the robot (e.g., name, type)
     * @return The singleton instance of LaunchCommand
     */
    public static Command getInstance(String robotName, JsonArray args) {
        instance.setName("launch");
        instance.setArguments(args);
        return instance;
    }

    /**
     * Executes the launch command to add a robot to the world.
     *
     * @param world The world in which the command is executed
     * @return A JsonObject containing the result of the command execution
     */
    @Override
    public JsonObject execute(World world) {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();
        try {
            // Extract name and type from arguments
            String robotName = getArguments().get(0).getAsString();
            String robotType = getArguments().get(1).getAsString();

            // Create a new Robot instance
            Robot robot = new Robot(robotName, robotType);

            // Add the robot to the world
            world.addRobot(robot);

            response.addProperty("result", "OK");
            data.addProperty("message", "Robot launched: " + robotName);
            response.add("data", data);
        } catch (Exception e) {
            response.addProperty("result", "ERROR");
            data.addProperty("message", "Failed to launch robot: " + e.getMessage());
            response.add("data", data);
        }
        return response;
    }
}