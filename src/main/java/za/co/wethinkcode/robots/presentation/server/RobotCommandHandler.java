package za.co.wethinkcode.robots.presentation.server;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.domain.model.UpdateResponse;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.domain.robot.Robot;

public class RobotCommandHandler {

    private final World world;

    public RobotCommandHandler(World world) {
        this.world = world;
    }

    /**
     * Processes a robot command and returns the JSON response.
     * @param commandJson The JSON command string.
     * @return The JSON response as a string.
     */
    public String processCommand(String commandJson) {
        try {
            String response = world.handleCommandAndGetResponse(commandJson).toString();
            JsonObject responseJson = com.google.gson.JsonParser.parseString(response).getAsJsonObject();
            if (responseJson.has("result") && "OK".equalsIgnoreCase(responseJson.get("result").getAsString())) {
                updateRobotState(responseJson);
            }
            return response;
        } catch (Exception e) {
            return ServerResponseFormatter.createErrorResponse("Invalid command: " + e.getMessage()).toString();
        }
    }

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