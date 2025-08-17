package za.co.wethinkcode.robots.application.Commands.server;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.infrastructure.persistence.WorldDatabaseManager;
import za.co.wethinkcode.robots.presentation.server.console.MultiServers;

import java.util.Scanner;

public class SaveCommand extends Command {
    private static SaveCommand instance;
    private String worldName;

    public SaveCommand() {
        super("save");
    }

    public static synchronized SaveCommand getInstance() {
        if (instance == null) {
            instance = new SaveCommand();
        }
        return instance;
    }

    public void setWorldName(String worldName) {
        this.worldName = worldName;
    }

    public String getWorldName() {
        return this.worldName;
    }

    @Override
    public JsonObject execute(World world) {
        // This method should handle the save logic when called from World.handleCommandAndGetResponse()
        // But save is typically a server command, not a robot command, so this might not be used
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

            // Print result based on success/failure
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

    public JsonObject save() {
        System.out.println("Saving world: " + worldName + "...");

        WorldDatabaseManager worldDBManager = null;
        try {
            // Get current world from MultiServers
            World currentWorld = MultiServers.getServer().getWorld();
            if (currentWorld == null) {
                JsonObject response = new JsonObject();
                response.addProperty("result", "ERROR");
                JsonObject data = new JsonObject();
                data.addProperty("message", "No active world to save");
                response.add("data", data);
                return response;
            }

            worldDBManager = new WorldDatabaseManager("world.db");

            // Check if world name already exists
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
            // Handle any exception
            JsonObject response = new JsonObject();
            response.addProperty("result", "ERROR");

            JsonObject data = new JsonObject();
            data.addProperty("message", "Failed to save world: " + e.getMessage());
            response.add("data", data);

            return response;
        } finally {
            // Always close the database connection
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

