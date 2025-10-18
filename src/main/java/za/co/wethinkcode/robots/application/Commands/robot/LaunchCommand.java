package za.co.wethinkcode.robots.application.Commands.robot;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;

/**
 * Command to launch a new robot into the world.
 * <p>
 * This class follows the singleton pattern — only one instance of the command exists,
 * but it is reconfigured with new arguments and robot name each time getInstance() is called.
 * </p>
 *
 * <p>
 * Responsibilities:
 * <ul>
 *   <li>Validate that the robot name is not already taken.</li>
 *   <li>Create and add a new {@link Robot} instance to the {@link World}.</li>
 *   <li>Return a structured JSON response describing the result.</li>
 * </ul>
 * </p>
 */
public class LaunchCommand extends Command {

    /** Singleton instance of LaunchCommand. */
    private static final LaunchCommand instance = new LaunchCommand("launch");

    /** Name of the robot to be launched. */
    private String robotName;

    /**
     * Private constructor to enforce singleton usage.
     *
     * @param name the name of the command ("launch")
     */
    private LaunchCommand(String name) {
        super(name);
    }

    /**
     * Returns the singleton instance of {@link LaunchCommand} configured with a robot name and arguments.
     *
     * @param robotName the name of the robot to be launched
     * @param args      a {@link JsonArray} where index 0 = robot name, index 1 = robot type
     * @return the configured singleton instance
     */
    public static Command getInstance(String robotName, JsonArray args) {
        instance.robotName = robotName;
        instance.setArguments(args);
        return instance;
    }

    /**
     * Executes the launch command by adding a new robot to the world.
     * <p>
     * The method validates input, ensures no duplicate names exist,
     * creates the robot, adds it to the world, and returns a JSON response.
     * </p>
     *
     * @param world The world in which the command is executed
     * @return A JsonObject representing the result of the command execution
     */
    @Override
    public JsonObject execute(World world) {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();

        try {
            // Validate robot type argument
            if (getArguments() == null || getArguments().isEmpty()) {
                response.addProperty("result", "ERROR");
                data.addProperty("message", "Missing robot type");
                response.add("data", data);
                return response;
            }

            // Extract robot type from first argument
            String type = getArguments().get(0).getAsString();

            // Ensure unique robot name in the world
            if (world.getRobotByName(robotName) != null) {
                response.addProperty("result", "ERROR");
                data.addProperty("message", "Robot '" + robotName + "' already exists in this world");
                response.add("data", data);
                return response;
            }

            // Create and add robot
            Robot newRobot = new Robot(robotName, type);
            world.addRobot(newRobot); // world.addRobot() already sets position and current robot

            // Success response
            response.addProperty("result", "OK");
            data.addProperty("message", "Robot launched: " + robotName);
            response.add("data", data);
            response.add("state", newRobot.state());

            return response;

        } catch (Exception e) {
            response.addProperty("result", "ERROR");
            data.addProperty("message", "Failed to launch robot: " + e.getMessage());
            response.add("data", data);
            return response;
        }
    }

}