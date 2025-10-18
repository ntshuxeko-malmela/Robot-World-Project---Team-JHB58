package za.co.wethinkcode.robots.application.Commands.robot;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.domain.world.World;

/**
 * The {@code HelpCommand} class lists available robot commands
 * that can be executed by an active robot instance.
 *
 * <p>This command provides an overview of movement, combat,
 * and informational commands available to the player or client robot.</p>
 *
 * <p>Example JSON Response:</p>
 * <pre>
 * {
 *   "result": "OK",
 *   "data": {
 *     "message": "Available commands: launch, forward, back, turn, ..."
 *   }
 * }
 * </pre>
 */
public class HelpCommand extends Command {

    /** Singleton instance of HelpCommand */
    private static final HelpCommand instance = new HelpCommand("help");

    /**
     * Private constructor setting the command name.
     * Ensures external classes use {@link #getInstance()}.
     *
     * @param name the name of the command (always "help")
     */
    private HelpCommand(String name) {
        super(name);
    }

    /**
     * Returns the singleton instance of {@code HelpCommand}.
     *
     * @return the singleton instance of HelpCommand
     */
    public static Command getInstance() {
        return instance;
    }

    /**
     * Executes the "help" command for robots.
     * Builds a JSON response listing available robot commands.
     *
     * @param world the {@link World} where the robot is located
     * @return a {@link JsonObject} containing the help message
     */
    @Override
    public JsonObject execute(World world) {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();

        // Build help message for robot-level commands
        String helpMessage = """
                Available robot commands:
                  HELP                - Show this help message.
                  STATE               - Display the robot's current state.
                  LAUNCH <type> <name> - Create and launch a new robot.
                  FORWARD <steps>     - Move the robot forward by <steps>.
                  BACK <steps>        - Move the robot backward by <steps>.
                  TURN <left|right>   - Rotate the robot.
                  LOOK                - Scan surroundings for obstacles or robots.
                  REPAIR              - Repair robot shields (takes time).
                  RELOAD              - Reload the robot's weapon (takes time).
                  FIRE                - Fire the robot’s weapon.
                  ORIENTATION         - Show current facing direction.
                """;

        data.addProperty("message", helpMessage);
        response.addProperty("result", "OK");
        response.add("data", data);
        return response;
    }
}
