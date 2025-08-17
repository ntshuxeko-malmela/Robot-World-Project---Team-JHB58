package za.co.wethinkcode.robots.application.Commands.server;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;

import za.co.wethinkcode.robots.presentation.client.ResponseFormatter;

/**
 * The Robots class represents a command to list the robots in the world.
 * It extends the Command class and implements the execute method to perform the listing action.
 */
public class RobotsCommand extends Command {

    private static RobotsCommand instance;

    /**
     * Private constructor for RobotsCommand.
     * Sets the command name to "robots".
     */
    RobotsCommand() {
        super("robots");
    }

    /**
     * Gets the singleton instance of RobotsCommand.
     * 
     * @return The singleton instance of RobotsCommand
     */
    public static synchronized RobotsCommand getInstance() {
        if (instance == null) {
            instance = new RobotsCommand();
        }
        return instance;
    }

    @Override
    public JsonObject execute(World world) {
        JsonObject response = new JsonObject();
        response.addProperty("result", "OK");
        com.google.gson.JsonArray robotsArray = new com.google.gson.JsonArray();
        for (Robot robot : world.getRobots()) {
            robotsArray.add(robot.state()); // state() should return a JsonObject
        }
        JsonObject data = new JsonObject();
        data.add("robots", robotsArray);
        response.add("data", data);
        return response;
    }

    /**
     * Prints the current state of the robots in the world.
     *
     * @param world the world to be printed
     */
    public void printRobots(World world) {
        if (world.getRobots().isEmpty()){
            System.out.println("There are currently no Robots in the world. ");
        }
        else
        {
            System.out.println("Robots currently in the World: ");
            for (Robot robot : world.getRobots()) {
                com.google.gson.JsonObject stateJson = com.google.gson.JsonParser.parseString(robot.state()).getAsJsonObject();
                System.out.print("name: " + robot.getName() +"\n" + ResponseFormatter.showState(stateJson));
                System.out.println();
            }
        }
    }
}
