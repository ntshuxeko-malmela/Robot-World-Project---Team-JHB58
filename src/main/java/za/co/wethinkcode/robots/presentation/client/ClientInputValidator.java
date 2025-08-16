package za.co.wethinkcode.robots.presentation.client;

import com.google.gson.JsonObject;

public class ClientInputValidator {

    /**
     * Validates the command input string.
     * @param input The command input to validate.
     * @return true if the input is valid, false otherwise.
     * @throws IllegalArgumentException with specific error message if validation fails.
     */
    public static boolean validateCommand(String input) throws IllegalArgumentException {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("Command cannot be null or empty");
        }

        String[] parts = input.trim().toLowerCase().split(" ");
        String command = parts[0];

        switch (command) {
            case "launch":
                return validateLaunchCommand(parts);
            case "forward":
            case "back":
                return validateMovementCommand(parts);
            case "turn":
                return validateTurnCommand(parts);
            case "state":
            case "look":
            case "fire":
            case "reload":
            case "repair":
            case "help":
            case "save":
            case "restore":
                return parts.length == 1;
            default:
                throw new IllegalArgumentException("Unsupported command: " + command);
        }
    }

    private static boolean validateLaunchCommand(String[] parts) {
        if (parts.length != 3 && parts.length != 5) {
            throw new IllegalArgumentException("Launch command requires: launch <type> <name> or launch <type> <name> <shields> <shots>");
        }
        String type = parts[1];
        if (!type.equals("sniper") && !type.equals("soldier") && !type.equals("hitbot")) {
            throw new IllegalArgumentException("Invalid robot type: " + type + ". Valid types: sniper, soldier, hitbot");
        }
        if (parts.length == 5) {
            try {
                int shields = Integer.parseInt(parts[3]);
                int shots = Integer.parseInt(parts[4]);
                if (shields <= 0 || shots <= 0) {
                    throw new IllegalArgumentException("Shields and shots must be positive numbers");
                }
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Shields and shots must be valid numbers");
            }
        }
        return true;
    }

    private static boolean validateMovementCommand(String[] parts) {
        if (parts.length != 2) {
            throw new IllegalArgumentException("Movement command requires: " + parts[0] + " <steps>");
        }
        try {
            int steps = Integer.parseInt(parts[1]);
            if (steps <= 0) {
                throw new IllegalArgumentException("Steps must be positive");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Steps must be a valid number");
        }
        return true;
    }

    private static boolean validateTurnCommand(String[] parts) {
        if (parts.length != 2) {
            throw new IllegalArgumentException("Turn command requires: turn <left|right>");
        }
        String direction = parts[1];
        if (!direction.equals("left") && !direction.equals("right")) {
            throw new IllegalArgumentException("Turn direction must be 'left' or 'right'");
        }
        return true;
    }
}