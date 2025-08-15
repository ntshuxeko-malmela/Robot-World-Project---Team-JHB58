package za.co.wethinkcode.robots.presentation.server;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class ServerInputValidator {
    private static final Set<String> VALID_CLIENT_COMMANDS = new HashSet<>(Arrays.asList(
            "launch", "forward", "back", "turn", "state", "look", "fire", "reload", "repair"
    ));
    private static final Set<String> VALID_SERVER_COMMANDS = new HashSet<>(Arrays.asList(
            "quit", "shutdown", "dump", "robots", "save", "restore"
    ));
    private static final Set<String> VALID_ROBOT_TYPES = new HashSet<>(Arrays.asList("sniper", "soldier", "hitbot"));
    private static final Set<String> VALID_TURN_DIRECTIONS = new HashSet<>(Arrays.asList("left", "right"));

    public static void validateClientCommand(JsonObject request, String robotName) {
        if (!request.has("command") || !request.has("robot") || !request.has("arguments")) {
            throw new IllegalArgumentException("Invalid JSON: Missing command, robot, or arguments");
        }
        String command = request.get("command").getAsString().toLowerCase();
        if (!VALID_CLIENT_COMMANDS.contains(command)) {
            throw new IllegalArgumentException("Invalid client command: " + command);
        }
        if (!request.get("robot").getAsString().equals(robotName)) {
            throw new IllegalArgumentException("Robot name mismatch: " + robotName);
        }
        JsonArray arguments = request.getAsJsonArray("arguments");

        switch (command) {
            case "launch":
                validateLaunch(arguments);
                break;
            case "forward":
            case "back":
                validateMovement(arguments, robotName);
                break;
            case "turn":
                validateTurn(arguments, robotName);
                break;
            case "state":
            case "look":
            case "fire":
            case "reload":
            case "repair":
                if (arguments.size() != 0) {
                    throw new IllegalArgumentException(command + " takes no arguments");
                }
                if (robotName == null) {
                    throw new IllegalArgumentException("Must specify robot for " + command);
                }
                break;
        }
    }

    public static void validateServerCommand(String input) {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("Command cannot be empty");
        }
        String[] parts = input.trim().toLowerCase().split("\\s+");
        String command = parts[0];
        if (!VALID_SERVER_COMMANDS.contains(command)) {
            throw new IllegalArgumentException("Unknown server command: " + command);
        }
        if (command.equals("save") || command.equals("restore")) {
            if (parts.length != 2) {
                throw new IllegalArgumentException(command + " requires world name");
            }
            String worldName = parts[1];
            if (!worldName.matches("[a-zA-Z0-9_]+")) {
                throw new IllegalArgumentException("World name must be alphanumeric or underscore");
            }
        } else if (parts.length != 1) {
            throw new IllegalArgumentException(command + " takes no arguments");
        }
    }

    private static void validateLaunch(JsonArray arguments) {
        if (arguments.size() != 1 && arguments.size() != 3) {
            throw new IllegalArgumentException("Launch requires type, optional shields, shots");
        }
        String type = arguments.get(0).getAsString().toLowerCase();
        if (!VALID_ROBOT_TYPES.contains(type)) {
            throw new IllegalArgumentException("Invalid robot type: " + type);
        }
        if (arguments.size() == 3) {
            try {
                int shields = arguments.get(1).getAsInt();
                int shots = arguments.get(2).getAsInt();
                if (shields <= 0 || shots <= 0) {
                    throw new IllegalArgumentException("Shields and shots must be positive");
                }
                switch (type) {
                    case "hitbot":
                        if (shields > 5 || shots > 5) {
                            throw new IllegalArgumentException("Hitbot shields/shots cannot exceed 5");
                        }
                        break;
                    case "soldier":
                        if (shields > 3 || shots > 3) {
                            throw new IllegalArgumentException("Soldier shields/shots cannot exceed 3");
                        }
                        break;
                    case "sniper":
                        if (shields > 1 || shots > 5) {
                            throw new IllegalArgumentException("Sniper shields cannot exceed 1, shots cannot exceed 5");
                        }
                        break;
                }
            } catch (Exception e) {
                throw new IllegalArgumentException("Invalid shields or shots: " + e.getMessage());
            }
        }
    }

    private static void validateMovement(JsonArray arguments, String robotName) {
        if (robotName == null) {
            throw new IllegalArgumentException("Must specify robot for movement");
        }
        if (arguments.size() != 1) {
            throw new IllegalArgumentException("Movement requires steps");
        }
        try {
            int steps = arguments.get(0).getAsInt();
            if (steps <= 0) {
                throw new IllegalArgumentException("Steps must be positive");
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid steps: " + e.getMessage());
        }
    }

    private static void validateTurn(JsonArray arguments, String robotName) {
        if (robotName == null) {
            throw new IllegalArgumentException("Must specify robot for turn");
        }
        if (arguments.size() != 1) {
            throw new IllegalArgumentException("Turn requires direction");
        }
        String direction = arguments.get(0).getAsString().toLowerCase();
        if (!VALID_TURN_DIRECTIONS.contains(direction)) {
            throw new IllegalArgumentException("Turn direction must be 'left' or 'right'");
        }
    }
}