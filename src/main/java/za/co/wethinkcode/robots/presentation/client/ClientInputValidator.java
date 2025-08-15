package za.co.wethinkcode.robots.presentation.client;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class ClientInputValidator {
    private static final Set<String> VALID_COMMANDS = new HashSet<>(Arrays.asList(
            "launch", "forward", "back", "turn", "state", "look", "fire", "reload", "repair", "help", "save", "restore"
    ));
    private static final Set<String> VALID_ROBOT_TYPES = new HashSet<>(Arrays.asList("sniper", "soldier", "hitbot"));
    private static final Set<String> VALID_TURN_DIRECTIONS = new HashSet<>(Arrays.asList("left", "right"));

    public static void validateCommand(String input, String robotName) {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("Command cannot be empty");
        }

        String[] parts = input.trim().toLowerCase().split(" ");
        if (parts.length == 0) {
            throw new IllegalArgumentException("Command cannot be empty");
        }

        String command = parts[0];
        if (!VALID_COMMANDS.contains(command)) {
            throw new IllegalArgumentException("Unknown command: " + command);
        }

        if (command.equals("launch")) {
            validateLaunchCommand(parts);
        } else if (command.equals("forward") || command.equals("back")) {
            validateMovementCommand(parts, robotName);
        } else if (command.equals("turn")) {
            validateTurnCommand(parts, robotName);
        } else if (command.equals("save") || command.equals("restore")) {
            validateWorldCommand(parts, robotName);
        } else {
            validateSimpleCommand(parts, robotName);
        }
    }

    private static void validateLaunchCommand(String[] parts) {
        if (parts.length != 3 && parts.length != 5) {
            throw new IllegalArgumentException("Launch format: launch <type> <name> [shields shots]");
        }
        String type = parts[1].toLowerCase();
        String name = parts[2];
        if (!VALID_ROBOT_TYPES.contains(type)) {
            throw new IllegalArgumentException("Invalid robot type: " + type);
        }
        if (!name.matches("[a-zA-Z0-9_]+")) {
            throw new IllegalArgumentException("Robot name must be alphanumeric or underscore");
        }
        if (parts.length == 5) {
            try {
                int shields = Integer.parseInt(parts[3]);
                int shots = Integer.parseInt(parts[4]);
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
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Shields and shots must be valid numbers");
            }
        }
    }

    private static void validateMovementCommand(String[] parts, String robotName) {
        if (robotName == null) {
            throw new IllegalArgumentException("Must launch a robot first");
        }
        if (parts.length != 2) {
            throw new IllegalArgumentException("Movement format: " + parts[0] + " <steps>");
        }
        try {
            int steps = Integer.parseInt(parts[1]);
            if (steps <= 0) {
                throw new IllegalArgumentException("Steps must be positive");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Steps must be a valid number");
        }
    }

    private static void validateTurnCommand(String[] parts, String robotName) {
        if (robotName == null) {
            throw new IllegalArgumentException("Must launch a robot first");
        }
        if (parts.length != 2) {
            throw new IllegalArgumentException("Turn format: turn <left|right>");
        }
        if (!VALID_TURN_DIRECTIONS.contains(parts[1].toLowerCase())) {
            throw new IllegalArgumentException("Turn direction must be 'left' or 'right'");
        }
    }

    private static void validateWorldCommand(String[] parts, String robotName) {
        if (robotName == null) {
            throw new IllegalArgumentException("Must launch a robot first");
        }
        if (parts.length != 2) {
            throw new IllegalArgumentException("World command format: " + parts[0] + " <worldname>");
        }
        String worldName = parts[1];
        if (!worldName.matches("[a-zA-Z0-9_]+")) {
            throw new IllegalArgumentException("World name must be alphanumeric or underscore");
        }
    }

    private static void validateSimpleCommand(String[] parts, String robotName) {
        if (robotName == null && !parts[0].equals("help")) {
            throw new IllegalArgumentException("Must launch a robot first");
        }
        if (parts.length != 1) {
            throw new IllegalArgumentException("Simple command format: " + parts[0]);
        }
    }
}