package za.co.wethinkcode.robots.presentation.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.util.Scanner;

public class LaunchHandler {
    public static String handleLaunchProcess(Scanner scanner, PrintStream out, BufferedReader in, ClientConfiguration config) {
        while (true) {
            String line = promptForCommand(scanner);
            try {
                ClientInputValidator.validateCommand(line, null); // No robotName yet
                if (!isLaunchCommand(line)) {
                    System.out.println("Invalid command. Format: launch <type> <name> [shields shots]");
                    continue;
                }

                String[] parts = line.split(" ");
                String type = parts[1].toLowerCase();
                String name = parts[2];

                JsonObject request = buildLaunchRequest(parts, name, type);
                if (request == null) {
                    continue;
                }

                if (sendAndHandleRequest(out, in, request, name, config)) {
                    return name;
                }
            } catch (IllegalArgumentException e) {
                ClientErrorHandler.handleClientError(e, "Invalid launch command");
            }
        }
    }

    private static String promptForCommand(Scanner scanner) {
        System.out.print("> Enter command: ");
        return scanner.nextLine().trim();
    }

    private static JsonObject buildLaunchRequest(String[] parts, String name, String type) {
        if (parts.length == 3) {
            return makeLaunchRequest(name, type);
        } else if (parts.length == 5) {
            try {
                int shields = Integer.parseInt(parts[3]);
                int shots = Integer.parseInt(parts[4]);
                if (shields <= 0 || shots <= 0) {
                    throw new IllegalArgumentException("Shields and shots must be positive");
                }
                return makeLaunchRequest(name, type, shields, shots);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid numbers for shields and shots");
            }
        }
        throw new IllegalArgumentException("Invalid launch format");
    }

    private static boolean sendAndHandleRequest(PrintStream out, BufferedReader in, JsonObject request, String name, ClientConfiguration config) {
        try {
            out.println(request);
            out.flush();

            String response = in.readLine();
            if (response == null) {
                ClientErrorHandler.handleConnectionError(new IOException("No response from server"), "No server response");
                return false;
            }

            JsonObject responseJson = JsonParser.parseString(response).getAsJsonObject();
            String result = responseJson.has("result") ? responseJson.get("result").getAsString() : "";

            if ("OK".equalsIgnoreCase(result)) {
                System.out.println("Robot '" + name + "' launched successfully.");
                String formatted = ResponseFormatter.formatResponse(responseJson);
                System.out.print(formatted);
                return true;
            } else {
                String error = getErrorMessage(responseJson);
                ClientErrorHandler.handleServerError(new Exception(error), "Launch failed");
                String formatted = ResponseFormatter.formatResponse(responseJson);
                System.out.print(formatted);
                return false;
            }
        } catch (IOException e) {
            ClientErrorHandler.handleConnectionError(e, "Failed to communicate with server");
            return false;
        } catch (Exception e) {
            ClientErrorHandler.handleClientError(e, "Error processing server response");
            return false;
        }
    }

    private static boolean isLaunchCommand(String line) {
        String[] parts = line.split(" ");
        return (parts.length == 3 || parts.length == 5) && parts[0].equalsIgnoreCase("launch");
    }

    private static JsonObject makeLaunchRequest(String name, String type, Integer shields, Integer shots) {
        JsonObject request = new JsonObject();
        request.addProperty("robot", name);
        request.addProperty("command", "launch");

        JsonArray args = new JsonArray();
        args.add(type);
        if (shields != null && shots != null) {
            args.add(shields);
            args.add(shots);
        }
        request.add("arguments", args);
        return request;
    }

    private static JsonObject makeLaunchRequest(String name, String type) {
        return makeLaunchRequest(name, type, null, null);
    }

    private static String getErrorMessage(JsonObject response) {
        if (response.has("data")) {
            JsonObject data = response.getAsJsonObject("data");
            return data.has("message") ? data.get("message").getAsString() : "Unknown error";
        }
        return "Unknown error";
    }
}