package za.co.wethinkcode.robots.application.Commands.server;

import com.google.gson.JsonObject;
import kotlin.Pair;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.infrastructure.persistence.WorldDatabaseManager;
import za.co.wethinkcode.robots.presentation.server.console.MultiServers;
import za.co.wethinkcode.robots.domain.world.World;
import java.sql.SQLException;

public class RestoreCommand extends Command {

    private static RestoreCommand instance;
    private String worldName;
    public RestoreCommand(){
        super("restore");
    }
    public static synchronized RestoreCommand getInstance() {
        if (instance == null) {
            instance = new RestoreCommand();
        }
        return instance;
    }
    public void setWorldName(String name) {
        this.worldName= name;
    }
    @Override
    public JsonObject execute(World world) {
        return null;
    }

    public void handleInput(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length < 2) {
            System.out.println("Please specify the world ID to restore.");
            return;
        }

        try {
            String name= parts[1];
            setWorldName(name);
            JsonObject result=this.restore();
            if (result.has("result") && "OK".equals(result.get("result").getAsString())) {
                System.out.println("World '" + name + "' restored successfully.");
            } else if (result.has("error")) {
                System.out.println("Failed to restore world: " + result.get("error").getAsString());
            }
        } catch (Exception e) {
            System.out.println("Error restoring world: " + e.getMessage());
        }// Call restore logic
    }
    public JsonObject restore(){
        // write code that will take go into the database retrieve the name of the world and start the server
        System.out.println("Restoring " + worldName + "....");
        WorldDatabaseManager worldDBManager = null;
        try {
            worldDBManager = new WorldDatabaseManager("world.db");
            Pair<World, JsonObject> restoredWorld = worldDBManager.loadWorld(worldName);

            if (restoredWorld != null) {
                MultiServers.getServer().setWorld(restoredWorld.getFirst());
                // Create success response
                JsonObject response = new JsonObject();
                response.addProperty("result", "OK");

                JsonObject data = new JsonObject();
                data.addProperty("message", "World '" + worldName + "' restored successfully");
                response.add("data", data);

                // Add world details to response
                response.add("world", restoredWorld.getSecond());

                return response;
                // Build and return success JsonObject if needed
            } else {
                JsonObject response = new JsonObject();
                response.addProperty("result", "ERROR");

                JsonObject data = new JsonObject();
                data.addProperty("message", "World '" + worldName + "' not found");
                response.add("data", data);

                return response;
            }
            // Build and return failure JsonObject if needed
//            worldDBManager.close();
        } catch (Exception e) {
            e.printStackTrace();
            JsonObject errorJson = new JsonObject();
            errorJson.addProperty("error", "Failed to restore world: " + e.getMessage());
            return errorJson;
            // Build and return error JsonObject if needed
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

