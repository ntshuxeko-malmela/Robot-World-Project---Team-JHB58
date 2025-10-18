package za.co.wethinkcode.robots.application.Commands.server;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.domain.world.World;

/**
 * The {@code HelpCommand} class provides a list of available server-level commands
 * that can be executed by the system administrator or server operator.
 *
 * <p>This command implements the {@link Command} interface and follows the
 * Singleton design pattern to ensure only one instance exists.</p>
 *
 * <p>Example JSON Response:</p>
 * <pre>
 * {
 *   "result": "OK",
 *   "data": {
 *     "message": "I can understand these commands: ..."
 *   }
 * }
 * </pre>
 */
public class HelpCommand extends Command {

    /** Singleton instance of HelpCommand */
    private static HelpCommand instance;

    /**
     * Private constructor that sets the command name to "help".
     * Prevents external instantiation (Singleton pattern).
     */
    private HelpCommand() {
        super("help");
    }

    /**
     * Returns the singleton instance of the {@code HelpCommand}.
     * Thread-safe to ensure only one instance is created.
     *
     * @return the singleton instance of HelpCommand
     */
    public static synchronized HelpCommand getInstance() {
        if (instance == null) {
            instance = new HelpCommand();
        }
        return instance;
    }

    /**
     * Executes the "help" command.
     * Generates a structured JSON response containing
     * descriptions of available server-level commands.
     *
     * @param world the current {@link World} instance (not directly used here)
     * @return a {@link JsonObject} with the help message
     */
    @Override
    public JsonObject execute(World world) {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();

        // Build help message for server-level commands
        String helpMessage = """
                I can understand these server commands:
                  HELP                - Show this help message.
                  DUMP                - Display world state (robots, obstacles, dimensions).
                  ROBOTS              - List all robots in the world.
                  SAVE <world_name>   - Save current world state.
                  RESTORE <world_name> - Restore world state by name.
                """;

        data.addProperty("message", helpMessage);
        response.addProperty("result", "OK");
        response.add("data", data);
        return response;
    }
}
