package za.co.wethinkcode.robots.application.Commands.server;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.infrastructure.persistence.WorldDatabaseManager;
import za.co.wethinkcode.robots.presentation.server.console.MultiServers;
import za.co.wethinkcode.robots.domain.world.World;

import java.sql.SQLException;
import java.util.Scanner;


public class SaveCommand extends Command {
    private static SaveCommand instance;
    private String name;
    private MultiServers server;

    public SaveCommand(){
        super("save");
    }
    public static synchronized SaveCommand getInstance() {
        if (instance == null) {
            instance = new SaveCommand();
        }
        return instance;
    }
    public void setWorldname(String worldname) {
        this.name = worldname;
    }

    public String getWorldName(){
        return this.name;
    }
    @Override
    public JsonObject execute(World world) {
        return null;
    }

    public void handleInput(String input,MultiServers server) {

        String[] parts = input.trim().split("\\s+");
        if (parts.length < 2) {
            System.out.println("Please specify the world name to save");
            return;
        }

        try {
            String name = parts[1];
            setWorldname(name);
            this.server=server;
            this.save();  // Call restore logic
        } catch (NumberFormatException | SQLException e) {
            System.out.println("Invalid world name format.");
        }
    }



    public void save() throws SQLException {
        System.out.println("Saving world...");
        try {
            WorldDatabaseManager worldDBManager = new WorldDatabaseManager("world.db");

            if(worldDBManager.ifNameExists(worldDBManager.getConnection(), getWorldName())){
                System.out.println("This world name " +getWorldName()+" already exists in our database.");
                System.out.println("Would you like to overwrite the existing one?");
                Scanner scanner = new Scanner(System.in);
                String response = scanner.nextLine().trim().toLowerCase();
                if (response.equalsIgnoreCase("yes")){
                    worldDBManager.deleteWorldByName(getWorldName());
                }else{
                    System.out.println("Aborting...");
                    return;
                }
            }

            World currentWorld = MultiServers.getWorldInstance();
            worldDBManager.saveWorld(currentWorld, getWorldName());
            worldDBManager.close();
            System.out.println("World saved successfully as: " + getWorldName());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


}
