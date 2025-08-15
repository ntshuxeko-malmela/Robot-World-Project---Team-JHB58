package za.co.wethinkcode.robots.domain.services;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.application.Commands.robot.*;
import za.co.wethinkcode.robots.application.Commands.robot.look.LookCommand;
import za.co.wethinkcode.robots.application.adapters.WorldOperationsAdapter;
import za.co.wethinkcode.robots.application.interfaces.WorldOperations;
import za.co.wethinkcode.robots.domain.model.OperationalStatus;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.infrastructure.server.ServerCommandProcessor;

public class CommandProcessorService implements ServerCommandProcessor {
    private final WorldOperations worldOps;
    private static World world;

    public CommandProcessorService(World worldInstance){
        world = worldInstance;
        this.worldOps = new WorldOperationsAdapter(worldInstance);
    }

    @Override
    public JsonObject processCommand(JsonObject request, String robotName){
        try{
            String commandName = request.get("command").getAsString();
            JsonArray args = request.get("arguments").getAsJsonArray();

            world.setCurrentRobotByName(robotName);
            JsonObject response = handleCommand(commandName,args, robotName);
            world.deleteDeadBots();
            return response;
        } catch (Exception e) {
            JsonObject errorResponse = new JsonObject();
            JsonObject data = new JsonObject();
            errorResponse.addProperty("result","ERROR");
            data.addProperty("message","Invalid command format: " + e.getMessage());
            errorResponse.add("data", data);
            return errorResponse;
        }
    }

    private JsonObject handleCommand(String commandName, JsonArray args, String robotName) {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();
        System.out.println("\nName:" + robotName + " , Command:" + commandName + " , Arguments:" + args);

        if ("orientation".equals(commandName)) {
            return createOrientationResponse(response, data);
        }

        if ("launch".equals(commandName) && isRobotNameInUse(robotName)) {
            return createErrorResponse(response, data, "Name is already use");
        }

        Command command;
        try {
            command = getCommand(commandName, args, robotName);
        } catch (Exception e) {
            return createExceptionResponse(response, data);
        }
        response = command.execute(worldOps);
        Robot currentRobot = world.getCurrentRobot();

        updateRobotStatus(response, currentRobot, commandName);
        return response;
    }

    private Command getCommand(String commandName, JsonArray args, String robotName) {
        return switch (commandName) {
            case "launch" -> LaunchCommand.getInstance(robotName, args);
            case "forward" -> MoveCommand.getInstance("forward", String.valueOf(args.get(0).getAsInt()));
            case "back" -> MoveCommand.getInstance("back", String.valueOf(args.get(0).getAsInt()));
            case "turn" -> TurnCommand.getInstance(String.valueOf(args.get(0)));
            case "state" -> StateCommand.getInstance();
            case "look" -> LookCommand.getInstance();
            case "help" -> null; // HelpCommand.getInstance();
            case "fire" -> FireCommand.getInstance();
            case "reload" -> ReloadCommand.getInstance();
            case "repair" -> RepairCommand.getInstance();
            default -> throw new IllegalArgumentException("Unsupported command");
        };
    }

    private void updateRobotStatus(JsonObject response, Robot currentRobot, String commandName) {
        if (response.has("result") && "OK".equals(response.get("result").getAsString())) {
            response.add("state", currentRobot.state());
            if (currentRobot.getStatus() != OperationalStatus.DEAD) {
                currentRobot.setStatus(OperationalStatus.NORMAL);
            }
        }

        if (shouldSetStatusToNormal(commandName, currentRobot)) {
            if (currentRobot.getStatus() != OperationalStatus.DEAD) {
                currentRobot.setStatus(OperationalStatus.NORMAL);
            }
        }
    }

    private boolean shouldSetStatusToNormal(String commandName, Robot robot) {
        return !commandName.equals("reload") &&
               !commandName.equals("repair") &&
               robot != null &&
               robot.getStatus() != OperationalStatus.DEAD;
    }

    private boolean isRobotNameInUse(String robotName) {
        for (Robot robot : world.getRobots()) {
            if (robot.getName().equals(robotName)) {
                return true;
            }
        }
        return false;
    }

    private JsonObject createErrorResponse(JsonObject response, JsonObject data, String message) {
        response.addProperty("result", "ERROR");
        data.addProperty("message", message);
        response.add("data", data);
        return response;
    }

    private JsonObject createOrientationResponse(JsonObject response, JsonObject data) {
        response.addProperty("result", "OK");
        data.addProperty("message", "Done");
        data.addProperty("orientation", world.getCurrentRobot().getCurrentDirection().toString());
        response.add("data", data);
        return response;
    }

    private JsonObject createExceptionResponse(JsonObject response, JsonObject data) {
        response.addProperty("result", "OK");
        data.addProperty("message", "Done");
        data.addProperty("data", world.getCurrentRobot().toString());
        response.add("data", data);
        return response;
    }
}
