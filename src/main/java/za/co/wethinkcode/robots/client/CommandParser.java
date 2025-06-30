package za.co.wethinkcode.robots.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;

public class CommandParser {
    
    public static JsonObject parseCommand(String input, String robotName){
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("Need a command");
        }

        String[] originalParts = input.trim().split(" ");
        String[] parts = input.trim().toLowerCase().split(" ");
        String cmd = parts[0];

        if (cmd.equals("launch")) {
            return handleLaunch(originalParts);
        } else if (cmd.equals("forward") || cmd.equals("back")) {
            return handleMovement(parts, robotName);
        } else if (cmd.equals("turn")) {
            return handleTurn(parts, robotName);
        } else if (cmd.equals("look") || cmd.equals("state") || cmd.equals("fire") || 
                   cmd.equals("repair") || cmd.equals("reload")) {
            return makeSimpleCommand(cmd, robotName);
        } else {
            return makeSimpleCommand(cmd, robotName);
        }
    }

    private static JsonObject handleLaunch(String[] parts){
        if (parts.length != 3) {
            throw new IllegalArgumentException("Need: launch <type> <name>");
        }

        String type = parts[1].toLowerCase();
        String name = parts[2]; // Keep original case for robot name

        if (!type.equals("sniper") && !type.equals("soldier") && !type.equals("hitbot")) {
            throw new IllegalArgumentException("Bad robot type: " + type);
        }

        JsonArray args = new JsonArray();
        args.add(type);
        return buildCommand("launch", name, args);
    }

    private static JsonObject handleMovement(String[] parts, String robotName) {
        if (parts.length != 2) {
            throw new IllegalArgumentException("Need: " + parts[0] + " <number>");
        }

        try {
            int steps = Integer.parseInt(parts[1]);
            if (steps <= 0) {
                throw new IllegalArgumentException("Steps must be positive");
            }
            JsonArray args = new JsonArray();
            args.add(steps);
            return buildCommand(parts[0], robotName, args);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Bad number: " + parts[1]);
        }
    }

    private static JsonObject handleTurn(String[] parts, String robotName) {
        if (parts.length != 2) {
            throw new IllegalArgumentException("Need: turn <left|right>");
        }

        String direction = parts[1].toLowerCase();
        if (!direction.equals("left") && !direction.equals("right")) {
            throw new IllegalArgumentException("Turn left or right, not: " + direction);
        }

        JsonArray args = new JsonArray();
        args.add(direction);
        return buildCommand("turn", robotName, args);
    }

    private static JsonObject makeSimpleCommand(String command, String robotName) {
        return buildCommand(command, robotName, new JsonArray());
    }

    private static JsonObject buildCommand(String command, String robotName, JsonArray arguments) {
        JsonObject cmd = new JsonObject();
        cmd.addProperty("robot", robotName);
        cmd.addProperty("command", command);
        cmd.add("arguments", arguments);
        return cmd;
    }
}
