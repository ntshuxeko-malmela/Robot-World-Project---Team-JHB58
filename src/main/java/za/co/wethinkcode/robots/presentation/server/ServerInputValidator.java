package za.co.wethinkcode.robots.presentation.server;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class ServerInputValidator {

    /**
     * Validates the incoming JSON command.
     * @param commandJson The JSON command string.
     * @return true if valid, false otherwise.
     * @throws IllegalArgumentException with specific error message if validation fails.
     */
    public static boolean validateCommand(String commandJson) throws IllegalArgumentException {
        if (commandJson == null || commandJson.trim().isEmpty()) {
            throw new IllegalArgumentException("Command JSON cannot be null or empty");
        }

        try {
            JsonObject command = JsonParser.parseString(commandJson).getAsJsonObject();
            if (!command.has("command") || !command.has("robot")) {
                throw new IllegalArgumentException("Command must include 'command' and 'robot' fields");
            }

            String cmd = command.get("command").getAsString().toLowerCase();
            String robotName = command.get("robot").getAsString();

            if (robotName == null || robotName.trim().isEmpty()) {
                throw new IllegalArgumentException("Robot name cannot be empty");
            }

            switch (cmd) {
                case "launch":
                    return validateLaunchCommand(command);
                case "forward":
                case "back":
                    return validateMovementCommand(command);
                case "turn":
                    return validateTurnCommand(command);
                case "state":
                case "look":
                case "fire":
                case "reload":
                case "repair":
                case "help":
                case "save":
                case "restore":
                    return validateSimpleCommand(command);
                default:
                    throw new IllegalArgumentException("Unsupported command: " + cmd);
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid JSON format: " + e.getMessage());
        }
    }

    private static boolean validateLaunchCommand(JsonObject command) {
        if (!command.has("arguments")) {
            throw new IllegalArgumentException("Launch command requires 'arguments' field");
        }
        JsonArray args = command.getAsJsonArray("arguments");
        if (args.size() < 1 || args.size() > 3) {
            throw new IllegalArgumentException("Launch command requires 1-3 arguments: type, [shields, shots]");
        }
        String type = args.get(0).getAsString().toLowerCase();
        if (!type.equals("sniper") && !type.equals("soldier") && !type.equals("hitbot")) {
            throw new IllegalArgumentException("Invalid robot type: " + type);
        }
        if (args.size() == 3) {
            try {
                int shields = args.get(1).getAsInt();
                int shots = args.get(2).getAsInt();
                if (shields <= 0 || shots <= 0) {
                    throw new IllegalArgumentException("Shields and shots must be positive");
                }
            } catch (Exception e) {
                throw new IllegalArgumentException("Shields and shots must be valid numbers");
            }
        }
        return true;
    }

    private static boolean validateMovementCommand(JsonObject command) {
        if (!command.has("arguments") || command.getAsJsonArray("arguments").size() != 1) {
            throw new IllegalArgumentException("Movement command requires one argument: steps");
        }
        try {
            int steps = command.getAsJsonArray("arguments").get(0).getAsInt();
            if (steps <= 0) {
                throw new IllegalArgumentException("Steps must be positive");
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Steps must be a valid number");
        }
        return true;
    }

    private static boolean validateTurnCommand(JsonObject command) {
        if (!command.has("arguments") || command.getAsJsonArray("arguments").size() != 1) {
            throw new IllegalArgumentException("Turn command requires one argument: direction");
        }
        String direction = command.getAsJsonArray("arguments").get(0).getAsString().toLowerCase();
        if (!direction.equals("left") && !direction.equals("right")) {
            throw new IllegalArgumentException("Turn direction must be 'left' or 'right'");
        }
        return true;
    }

    private static boolean validateSimpleCommand(JsonObject command) {
        if (!command.has("arguments") || command.getAsJsonArray("arguments").size() != 0) {
            throw new IllegalArgumentException("Simple command requires no arguments");
        }
        return true;
    }
}