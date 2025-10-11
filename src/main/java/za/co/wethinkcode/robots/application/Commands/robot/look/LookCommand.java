package za.co.wethinkcode.robots.application.Commands.robot.look;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.domain.world.World;

/**
 * LookCommand allows a robot to observe its surroundings in the world.
 * <p>
 * It uses {@link DetectedObjectDetails} to gather details of objects, obstacles,
 * and other robots within the robot's visibility range.
 * <p>
 * This class implements the Singleton pattern to ensure only one instance exists.
 */
public class LookCommand extends Command {

    // Singleton instance
    private static final LookCommand instance = new LookCommand("look");

    /**
     * Private constructor to enforce singleton pattern.
     *
     * @param name The name of the command.
     */
    private LookCommand(String name) {
        super(name);
    }

    /**
     * Returns the singleton instance of LookCommand.
     *
     * @return The singleton LookCommand instance.
     */
    public static Command getInstance() {
        return instance;
    }

    /**
     * Executes the Look command in the provided world context.
     * <p>
     * Gathers information about surrounding objects, obstacles, and robots
     * relative to the current robot's position.
     *
     * @param world The world in which the robot is located.
     * @return A JsonObject representing the result of the look command.
     *         The JSON has the following structure:
     *         <pre>
     *         {
     *             "result": "OK" | "ERROR",
     *             "data": {
     *                 "message": "...",
     *                 "objects": [...] // array of detected objects
     *             }
     *         }
     *         </pre>
     */
    @Override
    public JsonObject execute(World world) {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();

        try {
            if (world.getCurrentRobot() == null) {
                response.addProperty("result", "ERROR");
                data.addProperty("message", "No robot context active");
                response.add("data", data);
                return response;
            }

            if (world.getCurrentRobot().getPosition() == null) {
                response.addProperty("result", "ERROR");
                data.addProperty("message", "Robot has not been positioned");
                response.add("data", data);
                return response;
            }

            // Normal execution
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
