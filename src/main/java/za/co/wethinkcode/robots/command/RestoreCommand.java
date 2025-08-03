package za.co.wethinkcode.robots.command;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.world.World;

public class RestoreCommand extends Command{

    private static RestoreCommand instance;
    public RestoreCommand(){
        super("restore");
    }
    public static synchronized RestoreCommand getInstance() {
        if (instance == null) {
            instance = new RestoreCommand();
        }
        return instance;
    }
    @Override
    public JsonObject execute(World world) {
        return null;
    }
    public void restore(){
        // write code that will take go into the database retrieve the name of the world and start the server
        //with that name
    }
}

