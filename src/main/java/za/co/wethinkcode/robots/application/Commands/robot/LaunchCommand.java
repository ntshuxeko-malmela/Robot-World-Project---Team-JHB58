package za.co.wethinkcode.robots.application.Commands.robot;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;
import java.util.Random;
import static za.co.wethinkcode.robots.infrastructure.config.Config.*;
import za.co.wethinkcode.robots.presentation.client.ResponseFormatter;

/**
 * A command that represents launching a robot into the game world.
 * This command handles the creation and placement of a new robot in the world,
 * ensuring it's placed in a valid position and with the specified configuration.
 * <p>
 * The command follows a modified singleton pattern where the instance can be reconfigured
 * with different arguments for different launches.
 */
public class LaunchCommand extends Command {
    private static LaunchCommand instance;

    /**
     * Private constructor to create a Launch command with specific arguments.
     *
     * @param argument the name of the robot to launch
     * @param arguments JSON array containing:
     *                  [0] - robot type (String)
     *                  optionally [1] - max shields (Integer)
     *                  optionally [2] - max shots (Integer)
     */
    private LaunchCommand(String argument, JsonArray arguments) {
        super("launch", argument, arguments);
    }

    /**
     * Gets the singleton instance configured with the specified robot name and arguments.
     * <p>
     * If no instance exists, creates a new one. If an instance exists, reconfigures it
     * with the new arguments.
     *
     * @param robotName the name of the robot to launch
     * @param arguments JSON array containing robot configuration:
     *                  [0] - robot type (String)
     *                  optionally [1] - max shields (Integer)
     *                  optionally [2] - max shots (Integer)
     * @return the configured LaunchCommand instance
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
     * Helper method to update the arguments of an existing LaunchCommand instance using reflection.
     *
     * @param instance the LaunchCommand instance to update
     * @param robotName the new robot name to set
     * @param arguments the new arguments JSON array to set
     * @throws RuntimeException if reflection operations fail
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
     * Executes the launch command, creating and placing a new robot in the world.
     * <p>
     * The method:
     * - Creates a new robot with the specified configuration
     * - Finds a valid random position for the robot
     * - Adds the robot to the world
     * - Returns a JSON response with the result
     *
     * @param world the game world where the robot should be launched
     * @return JsonObject containing:
     *         - "result": "OK" if successful
     *         - "data": {
     *             "message": status message
     *           }
     */
    @Override
    public JsonObject execute(World world) {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();
        String robotType = getArguments().get(0).getAsString();
        if (world.getBots().stream().noneMatch(r -> r.getName().equals(getArgument()))) {
            Robot newRobot = createNewRobot(robotType);

            world.setCurrentRobot(newRobot);
            world.addRobot(newRobot);
            launchRobotIntoRandomPosition(world, newRobot);
            com.google.gson.JsonObject stateJson = com.google.gson.JsonParser.parseString(newRobot.state()).getAsJsonObject();
            System.out.println("Robot "+newRobot.getName() +  " launched into random Position: \n" + ResponseFormatter.showState(stateJson));

            response.addProperty("result", "OK");
            data.addProperty("message", "Robot '" + getArgument() + "' of type '" + robotType + "' launched.");
        }
        response.add("data", data);
        return response;
    }

    /**
     * Creates a new Robot instance based on the provided configuration.
     *
     * @param robotType the type of robot to create
     * @return the newly created Robot instance
     */
    private Robot createNewRobot(String robotType) {
        Robot newRobot;
        // Default direction for new robots
        za.co.wethinkcode.robots.domain.model.Direction direction = za.co.wethinkcode.robots.domain.model.Direction.NORTH;
        if (getArguments().size() == 3){
            int maxShields = getArguments().get(1).getAsInt();
            int maxShots = getArguments().get(2).getAsInt();
            newRobot = new Robot(getArgument(), direction, maxShields, maxShots);
        }else {
            newRobot = new Robot(getArgument(), direction);
        }
        return newRobot;
    }

    /**
     * Attempts to place the robot in a random valid position within the world.
     * <p>
     * Makes up to 100 attempts to find a valid position. If no valid position
     * is found after 100 attempts, places the robot at position (0,0).
     *
     * @param world the game world
     * @param newRobot the robot to position
     */
    private void launchRobotIntoRandomPosition(World world, Robot newRobot) {
        Random rand = new Random();
        for (int i = 0; i < 100; i++) {
            Position pos = new Position(rand.nextInt(HEIGHT), rand.nextInt(WIDTH));
            if (world.isLaunchAllowed(pos)) {
                newRobot.setPosition(pos);
                return;
            }
        }
        newRobot.setPosition(new Position(0, 0));
    }
}