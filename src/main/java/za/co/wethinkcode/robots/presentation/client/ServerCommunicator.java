//package za.co.wethinkcode.robots.presentation.client;
//
//import com.google.gson.JsonObject;
//import com.google.gson.JsonParser;
//
//import java.io.BufferedReader;
//import java.io.IOException;
//
///**
// * Handles communication with the game server, including reading server messages
// * and displaying formatted responses to the client console.
// */
//public class ServerCommunicator {
//
//    /**
//     * Listens to the server continuously and prints formatted responses.
//     * <p>
//     * If the server sends "quit" or the robot dies, the client exits.
//     *
//     * @param in BufferedReader connected to the server's output stream.
//     * @param robotName Name of the robot for display in prompts.
//     */
//    public static void listenToServer(BufferedReader in, String robotName) {
//        try {
//            String response;
//            while ((response = in.readLine()) != null) {
//                if (response.equalsIgnoreCase("quit")) {
//                    System.out.println("\nServer wants to quit. Bye!");
//                    System.exit(0);
//                }
//
//                try {
//                    JsonObject responseJson = JsonParser.parseString(response).getAsJsonObject();
//                    String formatted = ResponseFormatter.formatResponseWithPrompt(responseJson, robotName);
//                    System.out.print("\n" + formatted);
//
//                    if (robotIsDead(formatted)) {
//                        handleDeath();
//                    }
//
//                } catch (Exception e) {
//                    System.out.println("\nBad response from server:");
//                    System.out.println("  Raw: " + response + " Error: " + e.getMessage());
//                }
//            }
//        } catch (IOException e) {
//            System.out.println("Lost connection to server. " + e.getMessage());
//        }
//    }
//
//    /**
//     * Checks whether the robot is dead based on the formatted server response.
//     *
//     * @param formatted Formatted server response string.
//     * @return true if the robot is dead or the server requests quit, false otherwise.
//     */
//    private static boolean robotIsDead(String formatted) {
//        return formatted.contains("DEAD") || formatted.contains("QUIT");
//    }
//
//    /**
//     * Handles robot death by notifying the user and exiting the application.
//     */
//    private static void handleDeath() {
//        System.out.println("Robot is dead!");
//        System.out.println("Your robot got destroyed.");
//        System.out.println("\nRobot dead, bye!");
//        System.exit(0);
//    }
//}
