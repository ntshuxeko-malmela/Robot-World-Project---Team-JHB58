package za.co.wethinkcode.robots.application.Commands.robot;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;

/**
 * Command to repair the robot's health or shields.
 */
public class RepairCommand extends Command {
    private static final RepairCommand instance = new RepairCommand("repair");

    /**
     * Constructs a new RepairCommand with the specified name.
     *
     * @param name The name of the command
     */
    private RepairCommand(String name) {
        super(name);
    }

    /**
     * Gets the singleton instance of RepairCommand.
     *
     * @return The singleton instance of RepairCommand
     */
    public static Command getInstance() {
        return instance;
    }

    /**
     * Executes the repair command to restore the robot's health or shields.
     *
     * @param world The world in which the command is executed
     * @return A JsonObject containing the result of the command execution
     */
    @Override
    public JsonObject execute(World world) {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();

        // Get the current robot; throws NullPointerException if none exists
        Robot currentRobot = world.getCurrentRobot();
        if (currentRobot == null) {
            throw new NullPointerException("No current robot found.");
        }

        // Attempt to repair the robot
        boolean repairSuccessful = currentRobot.repair();
        if (repairSuccessful) {
            response.addProperty("result", "OK");
            data.addProperty("message", "Done"); // matches test expectation
        } else {
            response.addProperty("result", "ERROR");
            data.addProperty("message", "Repair failed");
        }

        response.add("data", data);
        return response;
    }
}
