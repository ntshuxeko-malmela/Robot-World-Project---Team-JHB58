package za.co.wethinkcode.robots.application.Commands.robot.look;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.application.Commands.robot.look.DetectedObjectDetails;
import za.co.wethinkcode.robots.domain.world.World;

/**
 * Command to look around and detect objects in the world.
 */
public class LookCommand extends Command {
    private static final LookCommand instance = new LookCommand("look");

    /**
     * Constructs a new LookCommand with the specified name.
     *
     * @param name The name of the command
     */
    private LookCommand(String name) {
        super(name);
    }

    /**
     * Gets the singleton instance of LookCommand.
     *
     * @return The singleton instance of LookCommand
     */
    public static Command getInstance() {
        return instance;
    }

    /**
     * Executes the look command to detect objects around the robot.
     *
     * @param world The world in which the command is executed
     * @return A JsonObject containing the result of the command execution
     */
    @Override
    public JsonObject execute(World world) {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();
        try {
            DetectedObjectDetails detector = new DetectedObjectDetails(world.getCurrentRobot().getPosition(), world);
            response.addProperty("result", "OK");
            data.addProperty("message", "Looked around");
            data.add("objects", detector.getSeenObjectDetails());
            response.add("data", data);
        } catch (Exception e) {
            response.addProperty("result", "ERROR");
            data.addProperty("message", "Failed to look: " + e.getMessage());
            response.add("data", data);
        }
        return response;
    }
}