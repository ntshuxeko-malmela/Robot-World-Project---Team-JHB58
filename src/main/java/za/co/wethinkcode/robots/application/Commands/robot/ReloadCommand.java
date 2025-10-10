package za.co.wethinkcode.robots.application.Commands.robot;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.domain.world.World;

/**
 * Command to reload the robot's ammunition.
 */
public class ReloadCommand extends Command {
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
     *
     * @param world The world in which the command is executed
     * @return A JsonObject containing the result of the command execution
     */
    @Override
    public JsonObject execute(World world) {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();
        try {
            world.reloadRobot();
            response.addProperty("result", "OK");
            data.addProperty("message", "Robot reloaded");
            response.add("data", data);
        } catch (Exception e) {
            response.addProperty("result", "ERROR");
            data.addProperty("message", "Failed to reload: " + e.getMessage());
            response.add("data", data);
        }
        return response;
    }
}