package za.co.wethinkcode.robots.application.Commands.server;

import com.google.gson.JsonObject;
import kotlin.Pair;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.application.services.MultiServerEngine;
import za.co.wethinkcode.robots.infrastructure.persistence.WorldDatabaseManager;
import za.co.wethinkcode.robots.presentation.server.Server;
import za.co.wethinkcode.robots.presentation.server.console.MultiServers;
import za.co.wethinkcode.robots.domain.world.World;
import java.sql.SQLException;

/**
 * A command that handles restoring a previously saved world state from the database.
 * This command manages the process of loading a saved world configuration and
 * applying it to the current server instance.
 * <p>
 * The command follows the singleton pattern to ensure only one instance exists.
 */
public class RestoreCommand extends Command {

    private static RestoreCommand instance;
    private String worldName;

    /**
     * Private constructor to enforce singleton pattern.
     */
    private RestoreCommand() {
        super("restore");
    }

    /**
     * Returns the singleton instance of RestoreCommand.
     *
     * @return the singleton RestoreCommand instance
     */
    public static synchronized RestoreCommand getInstance() {
        if (instance == null) {
            instance = new RestoreCommand();
        }
        return instance;
    }

    /**
     * Sets the name of the world to be restored.
     *
     * @param name the name of the world to restore from the database
     */
    public void setWorldName(String name) {
        this.worldName = name;
    }

    /**
     * Executes the restore command (currently not implemented).
     *
     * @param world the target world (unused in current implementation)
     * @return always returns null in current implementation
     */
    @Override
    public JsonObject execute(World world) {
        return null;
    }

    /**
     * Processes user input for the restore command.
     * Validates the input format and initiates the restore process.
     *
     * @param input the user input containing the restore command and world name
     */
    public void handleInput(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length < 2) {
            System.out.println("Please specify the world ID to restore.");
            return;
        }

        try {
            String name = parts[1];
            setWorldName(name);
            JsonObject result = this.restore();
            if (result.has("result") && "OK".equals(result.get("result").getAsString())) {
                System.out.println("World '" + name + "' restored successfully.");
            } else if (result.has("error")) {
                System.out.println("Failed to restore world: " + result.get("error").getAsString());
            }
        } catch (Exception e) {
            System.out.println("Error restoring world: " + e.getMessage());
        }
    }

    /**
     * Performs the actual restoration of a world from the database.
     * <p>
     * This method:
     * - Connects to the world database
     * - Attempts to load the specified world
     * - Sets the loaded world as the current server world if successful
     * - Returns a JSON object indicating the result
     *
     * @return JsonObject containing:
     *         - "result": "OK" if successful, "ERROR" if failed
     *         - "data": {
     *             "message": status message
     *           }
     *         - "world": world details (if successful)
     *         - "error": error message (if failed)
     * @throws SQLException if there are database access errors
     */
    public JsonObject restore() {
        System.out.println("Restoring " + worldName + "....");
        WorldDatabaseManager worldDBManager = null;
        try {
            worldDBManager = new WorldDatabaseManager("robotWorldsPU");
            Pair<World, JsonObject> restoredWorld = worldDBManager.loadWorld(worldName);

            if (restoredWorld != null) {
                MultiServerEngine server = MultiServers.getServer();
                if (server != null) {
                    server.setWorld(restoredWorld.getFirst());
                }
                // Use setWorldInstance to update all servers and the static world consistently
                MultiServers.setWorldInstance(restoredWorld.getFirst());

                JsonObject response = new JsonObject();
                response.addProperty("result", "OK");

                JsonObject data = new JsonObject();
                data.addProperty("message", "World '" + worldName + "' restored successfully");
                response.add("data", data);

                response.add("world", restoredWorld.getSecond());
                return response;
            } else {
                JsonObject response = new JsonObject();
                response.addProperty("result", "ERROR");

                JsonObject data = new JsonObject();
                data.addProperty("message", "World '" + worldName + "' not found");
                response.add("data", data);

                return response;
            }
        } catch (Exception e) {
            e.printStackTrace();
            JsonObject errorJson = new JsonObject();
            errorJson.addProperty("error", "Failed to restore world: " + e.getMessage());
            return errorJson;
        } finally {
            if (worldDBManager != null) {
                try {
                    worldDBManager.close();
                } catch (Exception e) {
                    System.err.println("Failed to close database: " + e.getMessage());
                }
            }
        }
    }
}