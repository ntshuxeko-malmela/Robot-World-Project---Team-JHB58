package za.co.wethinkcode.robots.presentation.server;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.infrastructure.persistence.WorldDatabaseManager;

public class RobotCommandHandler {

    private final World world;
    private final ServerCommandHandler serverCommandHandler;

    public RobotCommandHandler(World world, WorldDatabaseManager worldDatabaseManager) {
        this.world = world;
        this.serverCommandHandler = new ServerCommandHandler(world, worldDatabaseManager);
    }

    /**
     * Processes a robot command and returns the JSON response.
     * @param commandJson The JSON command string.
     * @return The JSON response as a string.
     */
    public String processCommand(String commandJson) {
        try {
            JsonObject commandObj = JsonParser.parseString(commandJson).getAsJsonObject();

            // Delegate command handling to ServerCommandHandler
            JsonObject responseJson = serverCommandHandler.handleCommand(commandObj, world);

            // Update robot state if command succeeded
            if (responseJson.has("result") && "OK".equalsIgnoreCase(responseJson.get("result").getAsString())) {
                updateRobotState(responseJson);
            }
            return responseJson.toString();
        } catch (Exception e) {
            return ServerResponseFormatter.createErrorResponse("Invalid command: " + e.getMessage()).toString();
        }
    }

    /**
     * Updates the JSON response with the current robot state.
     */
    private void updateRobotState(JsonObject responseJson) {
        Robot currentRobot = world.getCurrentRobot();
        if (currentRobot != null) {
            JsonObject state = new JsonObject();
            state.addProperty("name", currentRobot.getName());
            state.addProperty("position", currentRobot.getPosition().toString());
            state.addProperty("make", currentRobot.getType().toString());
            state.addProperty("direction", currentRobot.getCurrentDirection().toString());
            state.addProperty("shields", currentRobot.getShield());
            state.addProperty("shots", currentRobot.getShots());
            state.addProperty("status", currentRobot.getStatus().toString());
            responseJson.add("state", state);
        }
    }
}
