package za.co.wethinkcode.robots.application.Commands.robot;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.domain.world.World;

/**
 * Command to list available commands for the robot.
 */
public class HelpCommand extends Command {
    private static final HelpCommand instance = new HelpCommand("help");

    /**
     * Constructs a new HelpCommand with the specified name.
     *
     * @param name The name of the command
     */
    private HelpCommand(String name) {
        super(name);
    }

    /**
     * Gets the singleton instance of HelpCommand.
     *
     * @return The singleton instance of HelpCommand
     */
    public static Command getInstance() {
        return instance;
    }

    /**
     * Executes the help command to return a list of available commands.
     *
     * @param world The world in which the command is executed
     * @return A JsonObject containing the result of the command execution
     */
    @Override
    public JsonObject execute(World world) {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();
        response.addProperty("result", "OK");
        data.addProperty("message", "Available commands: launch, forward, back, turn, state, look, help, fire, reload, repair, orientation");
        response.add("data", data);
        return response;
    }
}