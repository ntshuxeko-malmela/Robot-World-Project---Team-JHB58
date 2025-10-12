package za.co.wethinkcode.robots.application.Commands.server;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.presentation.client.ResponseFormatter;

/**
 * Command to list all robots in the world.
 */
public class RobotsCommand extends Command {

    private static RobotsCommand instance;

    public RobotsCommand() {
        super("robots");
    }

    public static synchronized RobotsCommand getInstance() {
        if (instance == null) instance = new RobotsCommand();
        return instance;
    }

    @Override
    public JsonObject execute(World world) {
        JsonObject response = new JsonObject();
        response.addProperty("result", "OK");

        JsonArray robotsArray = new JsonArray();
        for (Robot robot : world.getRobots()) {
            robotsArray.add(createRobotStateJson(robot));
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
        if (world.getRobots().isEmpty()) {
            System.out.println("There are currently no Robots in the world.");
        } else {
            System.out.println("Robots currently in the World:");
            for (Robot robot : world.getRobots()) {
                JsonObject stateJson = createRobotStateJson(robot);
                System.out.print("name: " + robot.getName() + "\n" + ResponseFormatter.showState(stateJson));
                System.out.println();
            }
        }
    }

    /**
     * Builds a JSON representation of a Robot’s state (safe version).
     *
     * <p>This version avoids NullPointerExceptions by providing default values
     * for fields that may be null, such as direction or status.</p>
     *
     * @param robot The robot whose state to serialize into JSON
     * @return A JsonObject containing the robot’s attributes and current state
     */
    private JsonObject createRobotStateJson(Robot robot) {
        JsonObject stateJson = new JsonObject();

        // Safely handle nulls with defaults
        String name = (robot.getName() != null) ? robot.getName() : "(unknown)";
        String type = (robot.getType() != null) ? robot.getType() : "(unknown)";
        String direction = (robot.getCurrentDirection() != null)
                ? robot.getCurrentDirection().toString()
                : "UNKNOWN";
        String status = (robot.getStatus() != null)
                ? robot.getStatus().toString()
                : "UNKNOWN";
        String position = (robot.getPosition() != null)
                ? robot.getPosition().toString()
                : "(x: 0, y: 0)";

        // Build JSON
        stateJson.addProperty("name", name);
        stateJson.addProperty("type", type);
        stateJson.addProperty("position", position);
        stateJson.addProperty("direction", direction);
        stateJson.addProperty("shields", robot.getShield());
        stateJson.addProperty("shots", robot.getShots());
        stateJson.addProperty("status", status);

        return stateJson;
    }

}
