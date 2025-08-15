package za.co.wethinkcode.robots.presentation.server;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.domain.model.OperationalStatus;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.domain.model.UpdateResponse;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.robot.RobotType;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.infrastructure.server.IServerCommandProcessor;

public class RobotCommandHandler implements IServerCommandProcessor {
    private final World world;

    public RobotCommandHandler(World world) {
        this.world = world;
    }

    @Override
    public JsonObject processCommand(JsonObject request, String robotName) {
        try {
            ServerInputValidator.validateClientCommand(request, robotName);
            String command = request.get("command").getAsString();
            JsonArray arguments = request.getAsJsonArray("arguments");

            world.setCurrentRobotByName(robotName);
            Robot robot = world.getCurrentRobot();
            if (robot == null) {
                return ServerResponseFormatter.createErrorResponse("Robot not found: " + robotName);
            }

            switch (command.toLowerCase()) {
                case "launch":
                    return handleLaunch(arguments, robotName);
                case "forward":
                case "back":
                    return handleMovement(command, arguments);
                case "turn":
                    return handleTurn(arguments);
                case "look":
                    return handleLook();
                case "fire":
                    return handleFire();
                case "reload":
                    return handleReload();
                case "repair":
                    return handleRepair();
                case "state":
                    return handleState();
                default:
                    return ServerResponseFormatter.createErrorResponse("Unsupported command: " + command);
            }
        } catch (Exception e) {
            ServerErrorHandler.handleServerError(e, "Error processing command");
            return ServerResponseFormatter.createErrorResponse("Command error: " + e.getMessage());
        }
    }

    private JsonObject handleLaunch(JsonArray arguments, String robotName) {
        if (arguments.size() != 1 && arguments.size() != 3) {
            return ServerResponseFormatter.createErrorResponse("Launch requires type, optional shields, shots");
        }
        String type = arguments.get(0).getAsString().toLowerCase();
        int shields = arguments.size() == 3 ? arguments.get(1).getAsInt() : RobotType.SNIPER.getDefaultShields();
        int shots = arguments.size() == 3 ? arguments.get(2).getAsInt() : RobotType.SNIPER.getDefaultShots();  // RobotType.getDefaultShots(type);

        Robot robot = new Robot(type, robotName, shields, shots);
        Position position = new Position(0, 0); // Adjust based on world logic
        if (world.isLaunchAllowed(position)) {
            world.addRobot(robot);
            world.setCurrentRobot(robot);
            JsonObject data = new JsonObject();
            data.addProperty("message", "Robot launched successfully");
            return ServerResponseFormatter.createResponse("OK", data, robot.getState());
        }
        return ServerResponseFormatter.createErrorResponse("Launch failed: Position not allowed");
    }

    private JsonObject handleMovement(String command, JsonArray arguments) {
        if (arguments.size() != 1) {
            return ServerResponseFormatter.createErrorResponse("Movement requires steps");
        }
        int steps = arguments.get(0).getAsInt();
        if (command.equals("back")) steps = -steps;
        UpdateResponse response = world.updatePosition(steps);
        JsonObject data = new JsonObject();
        data.addProperty("message", response.toString());
        return ServerResponseFormatter.createResponse(response == UpdateResponse.SUCCESS ? "OK" : "ERROR",
                data, world.getCurrentRobot().getState());
    }

    private JsonObject handleTurn(JsonArray arguments) {
        if (arguments.size() != 1) {
            return ServerResponseFormatter.createErrorResponse("Turn requires direction");
        }
        String direction = arguments.get(0).getAsString().toLowerCase();
        world.getCurrentRobot().setCurrentDirection(world.getCurrentRobot().getCurrentDirection());
        JsonObject data = new JsonObject();
        data.addProperty("message", "Turned " + direction);
        return ServerResponseFormatter.createResponse("OK", data, world.getCurrentRobot().getState());
    }

    private JsonObject handleLook() {
        JsonObject data = new JsonObject();
        JsonArray objects = new JsonArray();
        world.getObstacles().forEach(obstacle -> {
            JsonObject obj = new JsonObject();
            obj.addProperty("type", "OBSTACLE");
            obj.addProperty("obstacle_type", obstacle.getType().toString());
            obj.addProperty("distance", calculateDistance(obstacle.getPosition()));
            obj.addProperty("direction", calculateDirection(obstacle.getPosition()));
            objects.add(obj);
        });
        world.getRobots().stream().filter(r -> !r.equals(world.getCurrentRobot())).forEach(robot -> {
            JsonObject obj = new JsonObject();
            obj.addProperty("type", "ROBOT");
            obj.addProperty("name", robot.getName());
            obj.addProperty("distance", calculateDistance(robot.getPosition()));
            obj.addProperty("direction", calculateDirection(robot.getPosition()));
            objects.add(obj);
        });
        data.add("objects", objects);
        return ServerResponseFormatter.createResponse("OK", data, world.getCurrentRobot().getState());
    }

    private JsonObject handleFire() {
        // Implement fire logic (e.g., check shots, hit robots)
        JsonObject data = new JsonObject();
        data.addProperty("message", "Fire not implemented");
        return ServerResponseFormatter.createResponse("ERROR", data, world.getCurrentRobot().getState());
    }

    private JsonObject handleReload() {
        world.getCurrentRobot().setStatus(OperationalStatus.RELOAD);
        JsonObject data = new JsonObject();
        data.addProperty("message", "Reloading...");
        return ServerResponseFormatter.createResponse("OK", data, world.getCurrentRobot().getState());
    }

    private JsonObject handleRepair() {
        world.getCurrentRobot().setStatus(OperationalStatus.REPAIR);
        JsonObject data = new JsonObject();
        data.addProperty("message", "Repairing...");
        return ServerResponseFormatter.createResponse("OK", data, world.getCurrentRobot().getState());
    }

    private JsonObject handleState() {
        JsonObject data = new JsonObject();
        data.addProperty("message", "Robot state");
        return ServerResponseFormatter.createResponse("OK", data, world.getCurrentRobot().getState());
    }

    private int calculateDistance(Position target) {
        Position current = world.getCurrentRobot().getPosition();
        return Math.abs(current.getX() - target.getX()) + Math.abs(current.getY() - target.getY());
    }

    private String calculateDirection(Position target) {
        // Simplified direction calculation
        return "unknown"; // Implement based on world logic
    }
}