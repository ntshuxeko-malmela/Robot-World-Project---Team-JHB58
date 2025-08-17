package za.co.wethinkcode.robots.presentation.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.ConnectException;
import java.net.Socket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Scanner;
import java.util.concurrent.TimeoutException;

import static za.co.wethinkcode.robots.infrastructure.config.Config.HOST;
import static za.co.wethinkcode.robots.infrastructure.config.Config.PORT;

/**
 * Handles the process of launching a robot from the client side.
 * <p>
 * This class prompts the user for a launch command, validates it,
 * builds the corresponding JSON request, sends it to the API server,
 * and processes the response.
 */
public class LaunchHandler {

    private static final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private static final String API_BASE_URL = "http://localhost:5050";

    /**
     * Handles the entire launch process including user input, request building, sending,
     * and response handling.
     *
     * @param scanner Scanner object used for reading user input.
     * @return The name of the successfully launched robot.
     */
    public static String handleLaunchProcess(Scanner scanner) {
        while (true) {
            String line = promptForCommand(scanner);

            if (!isLaunchCommand(line)) {
                System.out.println("Invalid command. Format: launch <robottype> <robotname> or launch <robottype> <robotname> <shields> <shots>");
                continue;
            }

            String[] parts = line.split(" ");
            String type = parts[1].toLowerCase();
            String name = parts[2];

            if (!isGoodRobotType(type)) {
                System.out.println("Invalid robot type. Valid types: sniper, soldier, hitbot");
                continue;
            }

            JsonObject request = buildLaunchRequest(parts, name, type);
            if (request == null) {
                continue;
            }

            if (sendAndHandleRequest(request, name)) {
                return name;
            }
        }
    }

    /**
     * Prompts the user for a command and reads a line from the scanner.
     *
     * @param scanner Scanner for reading user input.
     * @return The trimmed input string.
     */
    private static String promptForCommand(Scanner scanner) {
        System.out.print("> Enter command: ");
        return scanner.nextLine().trim();
    }

    /**
     * Builds the JSON request for launching a robot.
     *
     * @param parts The command split into parts.
     * @param name The name of the robot.
     * @param type The type of the robot.
     * @return JsonObject representing the launch request, or null if invalid.
     */
    private static JsonObject buildLaunchRequest(String[] parts, String name, String type) {
        if (parts.length == 3) {
            return makeLaunchRequest(name, type);
        }
        try {
            int shields = Integer.parseInt(parts[3]);
            int shots = Integer.parseInt(parts[4]);
            if (shields <= 0 || shots <= 0) {
                System.out.println("Shields and shots must be positive numbers");
                return null;
            }
            return makeLaunchRequest(name, type, shields, shots);
        } catch (NumberFormatException e) {
            System.out.println("Invalid numbers for shields and shots");
            return null;
        }
    }

    /**
     * Sends the JSON launch request to the API server and processes the response.
     *
     * @param request JSON request object.
     * @param name Name of the robot.
     * @return true if launch succeeded, false otherwise.
     */
    private static boolean sendAndHandleRequest(JsonObject request, String name) {
        try {
            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(API_BASE_URL + "/robot/" + name))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(request.toString()))
                    .build();

            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            boolean success = processApiCommand(response);

            if (success) {
                try (Socket test = new Socket(HOST, PORT)) {
                    return true;
                } catch (IOException e) {
                    System.out.println("Launch succeeded, game server unreachable after launch");
                    return false;
                }
            }
            return false;

        } catch (Exception ex) {
            handleHttpError(ex);
            return false;
        }
    }

    /**
     * Processes the API response after a launch command.
     *
     * @param response HTTP response from the API server.
     * @return true if launch was successful, false otherwise.
     */
    private static boolean processApiCommand(HttpResponse<String> response) {
        JsonObject responseJson = JsonParser.parseString(response.body()).getAsJsonObject();
        if (response.body() == null) {
            System.out.println("Empty response from server");
            return false;
        }

        if (response.statusCode() == 200 && "OK".equals(responseJson.get("result").getAsString())) {
            System.out.println("Robot launched successfully.");
            String formatted = ResponseFormatter.formatResponse(responseJson);
            System.out.print(formatted);
            return true;
        }

        String error = getErrorMessage(responseJson);
        System.out.println("Launch error: " + error);
        String formatted = ResponseFormatter.formatResponse(responseJson);
        System.out.print(formatted);
        return false;
    }

    /**
     * Handles HTTP-related errors when sending a request.
     *
     * @param e The exception encountered.
     */
    private static void handleHttpError(Exception e) {
        if (e instanceof ConnectException) {
            System.out.println("Cannot connect to server. Is it running?");
        } else if (e instanceof TimeoutException) {
            System.out.println("Request timed out. Retrying...");
        } else {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Checks if a command string is a launch command.
     *
     * @param line Command string.
     * @return true if it is a launch command.
     */
    private static boolean isLaunchCommand(String line) {
        String[] parts = line.split(" ");
        return (parts.length == 3 || parts.length == 5) && parts[0].equalsIgnoreCase("launch");
    }

    /**
     * Checks if the robot type is valid.
     *
     * @param type Robot type string.
     * @return true if the type is valid.
     */
    private static boolean isGoodRobotType(String type) {
        return type.equals("sniper") || type.equals("soldier") || type.equals("hitbot");
    }

    /**
     * Creates a JSON launch request with optional shields and shots.
     *
     * @param name Robot name.
     * @param type Robot type.
     * @param shields Optional shield value.
     * @param shots Optional shot value.
     * @return JsonObject representing the launch request.
     */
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

    /**
     * Creates a JSON launch request without shields and shots.
     *
     * @param name Robot name.
     * @param type Robot type.
     * @return JsonObject representing the launch request.
     */
    private static JsonObject makeLaunchRequest(String name, String type) {
        return makeLaunchRequest(name, type, null, null);
    }

    /**
     * Extracts the error message from a JSON response.
     *
     * @param response JSON response object.
     * @return Error message string, or "Unknown error" if not present.
     */
    private static String getErrorMessage(JsonObject response) {
        if (response.has("data")) {
            JsonObject data = response.getAsJsonObject("data");
            return data.has("message") ? data.get("message").getAsString() : "Unknown error";
        }
        return "Unknown error";
    }
}
