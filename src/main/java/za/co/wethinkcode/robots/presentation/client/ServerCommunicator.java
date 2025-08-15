package za.co.wethinkcode.robots.presentation.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.BufferedReader;
import java.io.IOException;

public class ServerCommunicator {
    public static void listenToServer(BufferedReader in, String robotName, ClientConfiguration config) {
        try {
            String response;
            while ((response = in.readLine()) != null) {
                if (response.equalsIgnoreCase("quit")) {
                    ClientErrorHandler.handleServerError(new Exception("Server requested quit"), "Server wants to quit");
                    System.exit(0);
                }

                try {
                    JsonObject responseJson = JsonParser.parseString(response).getAsJsonObject();
                    String formatted = ResponseFormatter.formatResponseWithPrompt(responseJson, robotName);
                    System.out.print("\n" + formatted);

                    if (robotIsDead(formatted)) {
                        handleDeath();
                    }
                } catch (Exception e) {
                    ClientErrorHandler.handleServerError(e, "Bad response from server: " + response);
                }
            }
        } catch (IOException e) {
            ClientErrorHandler.handleConnectionError(e, "Lost connection to server");
            System.exit(1);
        }
    }

    private static boolean robotIsDead(String formatted) {
        return formatted.contains("DEAD") || formatted.contains("QUIT");
    }

    private static void handleDeath() {
        System.out.println("Robot is dead!");
        System.out.println("Your robot got destroyed.");
        System.out.println("\nRobot dead, bye!");
        System.exit(0);
    }
}