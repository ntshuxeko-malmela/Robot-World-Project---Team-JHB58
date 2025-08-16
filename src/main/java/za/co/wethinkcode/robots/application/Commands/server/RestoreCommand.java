package za.co.wethinkcode.robots.application.Commands.server;

import com.google.gson.JsonObject;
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
            this.restore();  // Call restore logic
        } catch (NumberFormatException | SQLException e) {
            System.out.println("Invalid world ID format.");
        }
    }
    public void restore() throws SQLException {
        // write code that will take go into the database retrieve the name of the world and start the server
        System.out.println("Restoring ....");
        try {
            WorldDatabaseManager worldDBManager = new WorldDatabaseManager("world.db");
            World restoredWorld = worldDBManager.restoreWorld(worldDBManager.getConnection(), worldName);

            if (restoredWorld != null) {
                MultiServers.getServer().setWorld(restoredWorld);
                System.out.println("World restored successfully.");
                // Build and return success JsonObject if needed
            } else {
                System.out.println("World not found.");
                // Build and return failure JsonObject if needed
            }
            worldDBManager.close();
        } catch (SQLException e) {
            e.printStackTrace();
            // Build and return error JsonObject if needed
        }
        return;
    }
}
