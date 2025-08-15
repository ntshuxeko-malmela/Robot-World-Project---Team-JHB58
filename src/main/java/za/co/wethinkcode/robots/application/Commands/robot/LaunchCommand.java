package za.co.wethinkcode.robots.application.Commands.robot;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.application.interfaces.WorldOperations;

/**
 * The Launch class represents a command to launch a robot in the world.
 * It extends the Command class and implements the execute method to perform the launch action.
 */
public class LaunchCommand extends Command {

    private static LaunchCommand instance;

    /**
     * Private constructor to create a Launch command with a name and arguments.
     *
     * @param argument the robot name
     * @param arguments the JsonArray containing robot type
     */
    private LaunchCommand(String argument, JsonArray arguments) {
        super("launch", argument, arguments);
    }

    /**
     * Gets the singleton instance with the given robot name and arguments.
     *
     * @param robotName the name of the robot to launch
     * @param arguments the JsonArray containing robot type
     * @return The singleton instance of LaunchCommand configured with the specified arguments
     */
    public static synchronized LaunchCommand getInstance(String robotName, JsonArray arguments) {
        if (instance == null) {
            instance = new LaunchCommand(robotName, arguments);
        } else {
            setArguments(instance, robotName, arguments);
        }
        return instance;
    }


    /**
     * Helper method to set the arguments for an existing LaunchCommand instance.
     * 
     * @param instance the LaunchCommand instance to update
     * @param robotName the new robot name
     * @param arguments the new JsonArray of arguments
     */
    private static void setArguments(LaunchCommand instance, String robotName, JsonArray arguments) {
        try {
            java.lang.reflect.Field argumentField = Command.class.getDeclaredField("argument");
            java.lang.reflect.Field argumentsField = Command.class.getDeclaredField("arguments");

            argumentField.setAccessible(true);
            argumentsField.setAccessible(true);

            argumentField.set(instance, robotName);
            argumentsField.set(instance, arguments);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Constructs a Launch command with the specified name.
     * The name is set to "launch".
     */
    @Override
    public JsonObject execute(WorldOperations worldOps) {
        JsonArray args = getArguments();
        if (args != null && args.size() >= 2) {
            String robotType = args.get(0).getAsString();
            String robotName = args.get(1).getAsString();
            return worldOps.addRobot(robotType, robotName);
        }
        return createErrorResponse("Invalid launch arguments");
    }

    private JsonObject createErrorResponse(String message) {
        JsonObject response = new JsonObject();
        response.addProperty("result", "ERROR");
        JsonObject data = new JsonObject();
        data.addProperty("message", message);
        response.add("data", data);
        return response;
    }
}
