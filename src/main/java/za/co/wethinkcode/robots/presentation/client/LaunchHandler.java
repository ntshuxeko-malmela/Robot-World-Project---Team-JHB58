package za.co.wethinkcode.robots.presentation.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;

/**
 * Handles the robot launch process using the API server.
 */
public class LaunchHandler {
    private static final HttpClient httpClient = HttpClient.newHttpClient();
    private static final String API_BASE_URL = "http://localhost:5050";

    /**
     * Handles the launch process, prompting for input and sending launch request.
     *
     * @param input Scanner for user input
     * @return The launched robot name
     * @throws IOException If network error occurs
     */
    public static String handleLaunchProcess(Scanner input) throws IOException, InterruptedException {
        while (true) {
            System.out.print("Launch> ");
            String launchCommand = input.nextLine().trim();

            if (launchCommand.startsWith("launch ")) {
                String[] parts = launchCommand.split(" ");
                if (parts.length == 3) {
                    String type = parts[1];
                    String name = parts[2];
                    JsonObject response = sendLaunchRequest(type, name);
                    if ("OK".equals(response.get("result").getAsString())) {
                        System.out.println("Robot launched successfully!");
                        return name;
                    } else {
                        System.out.println("Launch failed: " + response.getAsJsonObject("data").get("message").getAsString());
                    }
                } else {
                    System.out.println("Invalid launch format. Use: launch <type> <name>");
                }
            } else {
                System.out.println("Invalid command. Use 'launch <type> <name>'");
            }
        }
    }

    /**
     * Sends HTTP POST request to launch a robot.
     *
     * @param type Robot type
     * @param name Robot name
     * @return JsonObject response from server
     * @throws IOException If network error
     */
    private static JsonObject sendLaunchRequest(String type, String name) throws IOException, InterruptedException {
        JsonObject requestJson = new JsonObject();
        requestJson.addProperty("robot", name);
        requestJson.addProperty("command", "launch");
        JsonArray args = new JsonArray();
        args.add(type);
        args.add(3); // Default shields
        args.add(3); // Default shots
        requestJson.add("arguments", args);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_BASE_URL + "/robot/" + name))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestJson.toString()))
                .build();

        HttpResponse<String> httpResponse = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return JsonParser.parseString(httpResponse.body()).getAsJsonObject();
    }
}