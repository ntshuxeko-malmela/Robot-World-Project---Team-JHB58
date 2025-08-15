package za.co.wethinkcode.robots.application.Commands.robot;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.application.interfaces.WorldOperations;

/**
 * Handles the "help" command.
 * Provides a list of available commands and their basic usage formats
 * back to the client within a JSON response.
 */
public class HelpCommand extends Command {

    // Singleton instance
    private static HelpCommand instance;

    /**
     * Private constructor for HelpCommand.
     * Sets the command name to "help".
     */
    private HelpCommand() {
        super("help");
    }

    /**
     * Gets the singleton instance of HelpCommand.
     * 
     * @return The singleton instance of HelpCommand
     */
    public static synchronized HelpCommand getInstance() {
        if (instance == null) instance = new HelpCommand();
        return instance;
    }

    /**
     * Executes the help command.
     * Generates a JSON response containing a list of available commands.
     *
     * @param worldOps The current WorldOperations object (not directly used by help, but required by the method signature).
     * @return A JsonObject containing the help message under the "data" field, with a "result" of "OK".
     */
    @Override
    public JsonObject execute(WorldOperations worldOps) {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();

        String helpMessage = """
                I can understand these commands:
                  HELP                - Show this help message.
                  STATE               - Ask for the robot's current state.
                  LAUNCH <type> <name> - Launch a new robot (e.g., LAUNCH sniper HAL).
                  FORWARD <steps>     - Move robot forward by specified steps.
                  BACK <steps>        - Move robot backward by specified steps.
                  TURN left/right     - Turn robot left or right.
                  FIRE                - Fire at target in robot's direction.
                  RELOAD              - Reload robot's weapon.
                  REPAIR              - Repair robot's shields.
                  LOOK                - Look around for obstacles and other robots.
                """;

        response.addProperty("result", "OK");
        data.addProperty("message", helpMessage);
        response.add("data", data);
        return response;
    }
}
