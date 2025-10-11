package za.co.wethinkcode.robots.application.Commands.robot;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.domain.world.World;

/**
 * Command to retrieve the current state of a robot.
 */
public class StateCommand extends Command {
    private static final StateCommand instance = new StateCommand("state");

    /**
     * Constructs a new StateCommand with the specified name.
     *
     * @param name The name of the command
     */
    private StateCommand(String name) {
        super(name);
    }

    /**
     * Gets the singleton instance of StateCommand.
     *
     * @return The singleton instance of StateCommand
     */
    public static Command getInstance() {
        return instance;
    }

    /**
     * Executes the state command to retrieve the robot's current state.
     *
     * @param world The world in which the command is executed
     * @return A JsonObject containing the result of the command execution
     */
    @Override
    public JsonObject execute(World world) {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();
        if (world.getCurrentRobot() == null) {
            response.addProperty("result", "ERROR");
            data.addProperty("message", "No active robot. Cannot get state.");
            response.add("data", data);
            return response;
        }
        response.addProperty("result", "OK");
        data.addProperty("message", "Current robot state");
        response.add("data", data);
        response.add("state", com.google.gson.JsonParser.parseString(world.getCurrentRobot().state()).getAsJsonObject());
        return response;
    }
}