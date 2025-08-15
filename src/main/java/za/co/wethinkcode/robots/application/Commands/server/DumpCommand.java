package za.co.wethinkcode.robots.application.Commands.server;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.application.interfaces.WorldOperations;

/**
 * The Dump class represents a command to dump the current state of the world.
 * It extends the Command class and implements the execute method to perform the dump action.

 */
public class DumpCommand extends Command {
    // Singleton instance
    private static DumpCommand instance;

    /**
     * Private constructor for DumpCommand.
     * Sets the command name to "dump".
     */
    private DumpCommand() {
        super("dump");
    }

    /**
     * Gets the singleton instance of DumpCommand.
     *
     * @return The singleton instance of DumpCommand
     */
    public static synchronized DumpCommand getInstance() {
        if (instance == null) {
            instance = new DumpCommand();
        }
        return instance;
    }


    @Override
    public JsonObject execute(WorldOperations worldOps) {
        return worldOps.getWorldStatus();
    }
}
