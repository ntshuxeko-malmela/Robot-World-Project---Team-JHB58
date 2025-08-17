package za.co.wethinkcode.robots.application.Commands.server;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.infrastructure.persistence.WorldDatabaseManager;
import za.co.wethinkcode.robots.presentation.server.console.MultiServers;

import java.util.Scanner;

/**
 * A command that handles saving the current world state to the database.
 * This command manages the process of persisting the current world configuration
 * including all robots, obstacles, and world state.
 * <p>
 * The command follows the singleton pattern to ensure only one instance exists.
 * It provides both direct execution and console input handling capabilities.
 */
public class SaveCommand extends Command {
    private static SaveCommand instance;
    private String worldName;

    /**
     * Private constructor to enforce singleton pattern.
     */
    private SaveCommand() {
        super("save");
    }

    /**
     * Returns the singleton instance of SaveCommand.
     *
     * @return the singleton SaveCommand instance
     */
    public static synchronized SaveCommand getInstance() {
        if (instance == null) {
            instance = new SaveCommand();
        }
        return instance;
    }

    /**
     * Sets the name to be used for saving the world.
     *
     * @param worldName the name to give the saved world
     */
    public void setWorldName(String worldName) {
        this.worldName = worldName;
    }

    /**
     * Gets the currently set world name for saving.
     *
     * @return the name set for the world to be saved
     */
    public String getWorldName() {
        return this.worldName;
    }

    /**
     * Executes the save command, persisting the current world state.
     * Validates that a world name has been specified before proceeding.
     *
     * @param world the world instance to save (unused as it gets current world from MultiServers)
     * @return JsonObject containing:
     *         - "result": "OK" if successful, "ERROR" if failed
     *         - "data": {
     *             "message": status message
     *           }
     */
    @Override
    public JsonObject execute(World world) {
        if (worldName == null || worldName.isEmpty()) {
            JsonObject error = new JsonObject();
            error.addProperty("result", "ERROR");
            JsonObject data = new JsonObject();
            data.addProperty("message", "World name not specified");
            error.add("data", data);
            return error;
        }
        return save();
    }

    /**
     * Processes console input for the save command.
     * Validates the input format and initiates the save process.
     * Provides user feedback about the operation's success or failure.
     *
     * @param input the user input containing the save command and world name
     * @param servers the MultiServers instance containing the world to save
     */
    public void handleInput(String input, MultiServers servers) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length < 2) {
            System.out.println("Please specify the world name to save.");
            return;
        }

        try {
            String name = parts[1];
            setWorldName(name);
            JsonObject result = this.save();

            if (result.has("result") && "OK".equals(result.get("result").getAsString())) {
                System.out.println("World '" + name + "' saved successfully.");
            } else if (result.has("result") && "ERROR".equals(result.get("result").getAsString())) {
                JsonObject data = result.getAsJsonObject("data");
                String message = data != null ? data.get("message").getAsString() : "Unknown error";
                System.out.println("Failed to save world: " + message);
            } else if (result.has("status") && "cancelled".equals(result.get("status").getAsString())) {
                System.out.println("Save operation cancelled.");
            }
        } catch (Exception e) {
            System.out.println("Error saving world: " + e.getMessage());
        }
    }

    /**
     * Performs the actual saving of the current world to the database.
     * <p>
     * This method:
     * - Checks if a world name exists and prompts for overwrite confirmation
     * - Handles user cancellation of overwrite operations
     * - Persists the complete world state to the database
     * - Manages database connections and resources
     *
     * @return JsonObject containing:
     *         - "result": "OK" if successful, "ERROR" if failed, "status": "cancelled" if user cancelled
     *         - "data": {
     *             "message": detailed status message
     *           }
     *         - "world": world details (if successful)
     */
    public JsonObject save() {
        System.out.println("Saving world: " + worldName + "...");

        WorldDatabaseManager worldDBManager = null;
        try {
            World currentWorld = MultiServers.getServer().getWorld();
            if (currentWorld == null) {
                JsonObject response = new JsonObject();
                response.addProperty("result", "ERROR");
                JsonObject data = new JsonObject();
                data.addProperty("message", "No active world to save");
                response.add("data", data);
                return response;
            }

            worldDBManager = new WorldDatabaseManager("robotWorldsPU");

            // Handle existing world name
            if (worldDBManager.ifNameExists(getWorldName())) {
                System.out.println("World '" + getWorldName() + "' already exists. Overwrite? (yes/no)");
                Scanner scanner = new Scanner(System.in);
                String response = scanner.nextLine().trim();

                if (!response.equalsIgnoreCase("yes") && !response.equalsIgnoreCase("y")) {
                    JsonObject cancelResponse = new JsonObject();
                    cancelResponse.addProperty("status", "cancelled");
                    JsonObject data = new JsonObject();
                    data.addProperty("message", "Save operation cancelled by user");
                    cancelResponse.add("data", data);
                    return cancelResponse;
                }

                // Delete existing world before saving new one
                worldDBManager.deleteWorldByName(getWorldName());
            }

            // Save the world
            JsonObject worldJson = worldDBManager.saveWorld(currentWorld, getWorldName());

            // Create success response
            JsonObject response = new JsonObject();
            response.addProperty("result", "OK");

            JsonObject data = new JsonObject();
            data.addProperty("message", "World '" + getWorldName() + "' saved successfully");
            response.add("data", data);

            // Add world details to response
            response.add("world", worldJson);

            return response;

        } catch (Exception e) {
            JsonObject response = new JsonObject();
            response.addProperty("result", "ERROR");

            JsonObject data = new JsonObject();
            data.addProperty("message", "Failed to save world: " + e.getMessage());
            response.add("data", data);

            return response;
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