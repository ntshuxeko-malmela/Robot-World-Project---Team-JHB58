package za.co.wethinkcode.robots.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.util.Scanner;

public class LaunchHandler {
    
    public static String handleLaunchProcess(Scanner scanner, PrintStream out, BufferedReader in) {
        while (true) {
            System.out.print("> Enter command: ");
            String line = scanner.nextLine().trim();
            
            if (!isLaunchCommand(line)) {
                System.out.println("Invalid command. Format: launch <robottype> <robotname>");
                continue;
            }
            
            String[] parts = line.split(" ");
            String type = parts[1].toLowerCase();
            String name = parts[2];
            
            if (!isGoodRobotType(type)) {
                System.out.println("Invalid robot type. Valid types: sniper, soldier, hitbot");
                continue;
            }
            
            JsonObject request = makeLaunchRequest(name, type);
            
            try {
                out.println(request);
                out.flush();
                
                String response = in.readLine();
                if (response == null) {
                    System.out.println("No response from server. Retrying...");
                    continue;
                }
                
                JsonObject responseJson = JsonParser.parseString(response).getAsJsonObject();
                String result = responseJson.has("result") ? responseJson.get("result").getAsString() : "";
                
                if ("OK".equalsIgnoreCase(result)) {
                    System.out.println("Robot launched successfully.");
                    String formatted = ResponseFormatter.formatResponse(responseJson);
                    System.out.print(formatted);
                    return name;
                } else {
                    String error = getErrorMessage(responseJson);
                    System.out.println("Launch error: " + error);
                    String formatted = ResponseFormatter.formatResponse(responseJson);
                    System.out.print(formatted);
                }
                
            } catch (IOException e) {
                System.out.println("Failed to get response. Retrying... " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Something went wrong. Retrying... " + e.getMessage());
            }
        }
    }
    
    private static boolean isLaunchCommand(String line) {
        String[] parts = line.split(" ");
        return parts.length == 3 && parts[0].equalsIgnoreCase("launch");
    }
    
    private static boolean isGoodRobotType(String type) {
        return type.equals("sniper") || type.equals("soldier") || type.equals("hitbot");
    }
    
    private static JsonObject makeLaunchRequest(String name, String type) {
        JsonObject request = new JsonObject();
        request.addProperty("robot", name);
        request.addProperty("command", "launch");
        
        JsonArray args = new JsonArray();
        args.add(type);
        request.add("arguments", args);
        
        return request;
    }
    
    private static String getErrorMessage(JsonObject response) {
        if (response.has("data")) {
            JsonObject data = response.getAsJsonObject("data");
            return data.has("message") ? data.get("message").getAsString() : "Unknown error";
        }
        return "Unknown error";
    }
}
