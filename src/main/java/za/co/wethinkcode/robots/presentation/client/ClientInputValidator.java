package za.co.wethinkcode.robots.presentation.client;

import com.google.gson.JsonObject;

/**
 * Validates command input strings entered by the client.
 * <p>
 * Ensures that all robot commands follow the expected syntax and constraints
 * before being sent to the server.
 */
public class ClientInputValidator {

    /**
     * Validates the command input string.
     *
     * @param input The command input to validate.
     * @return true if the input is valid.
     * @throws IllegalArgumentException if the command is invalid, with a message describing the issue.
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

    /**
     * Validates the launch command.
     *
     * @param parts The command split into parts.
     * @return true if the launch command is valid.
     * @throws IllegalArgumentException if the command format or values are invalid.
     */
    private static boolean validateLaunchCommand(String[] parts) {
        if (parts.length != 3 && parts.length != 5) {
            throw new IllegalArgumentException(
                    "Launch command requires: launch <type> <name> or launch <type> <name> <shields> <shots>");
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

    /**
     * Validates movement commands like "forward" or "back".
     *
     * @param parts The command split into parts.
     * @return true if the movement command is valid.
     * @throws IllegalArgumentException if the number of steps is invalid or not a positive number.
     */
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

    /**
     * Validates turn commands.
     *
     * @param parts The command split into parts.
     * @return true if the turn command is valid.
     * @throws IllegalArgumentException if the direction is not "left" or "right".
     */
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
