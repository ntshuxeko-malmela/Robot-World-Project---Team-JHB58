package za.co.wethinkcode.robots.application.services;

import com.google.gson.*;
import java.io.*;
import java.net.*;
import za.co.wethinkcode.robots.application.Commands.robot.*;
import za.co.wethinkcode.robots.infrastructure.server.ServerCommandProcessor;

/**
 * Server class to handle client connections and process commands.
 */


public class Server implements Runnable{
    private String robotName;
    private final Socket socket;
    private final ServerCommandProcessor commandProcessor;

    /**
     * Constructor to initialize the server with a socket and world instance.
     *
     * @param socket The socket for client connection.
     * @param commandProcessor The command processor to process commands.
     * @throws IOException If an I/O error occurs when creating the input/output streams.
     */

    public Server(Socket socket, ServerCommandProcessor commandProcessor) throws IOException {
        String clientMachine = socket.getInetAddress().getHostName();
        System.out.println("Connection from " + clientMachine);
        this.socket = socket;
        this.commandProcessor = commandProcessor;
    }

    /**
     * The main method that runs the server and handles client requests.
     */
    public void run() {
        try(PrintStream out = new PrintStream(socket.getOutputStream());
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            String messageFromClient;
            while((messageFromClient = in.readLine()) != null) {
                // Handle simple quit command
                if ("quit".equalsIgnoreCase(messageFromClient.trim())) {
                    sendQuit();
                    break;
                }

                try {
                    JsonObject request = JsonParser.parseString(messageFromClient).getAsJsonObject();
                    robotName = request.get("robot").getAsString();
                    if (!ClientConnectManager.isRobotConnected(robotName)) {
                        ClientConnectManager.registerRobotWithServer(robotName, this);
                    }
                    JsonObject response = commandProcessor.processCommand(request,robotName);
                    System.out.println("Server response: " + response);
                    out.println(response);
                } catch (Exception e) {
                    // Handle malformed JSON or other parsing errors
                    System.out.println("Error parsing client message: " + messageFromClient + " - " + e.getMessage());
                    break;
                }
            }
        } catch (SocketException e){
            System.out.println("Client Socket has been closed " + e.getMessage());
        } catch(IOException ex) {
            System.out.println("Error with taking input " + ex.getMessage());
            throw new RuntimeException(ex);
        }
    }

    /**
     * Sends a quit message to the client and closes the socket connection.
     * It also removes the robot from the client handler map.
     */
    public void sendQuit() {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();
        response.addProperty("result", "OK");
        data.addProperty("message", "QUIT");
        response.add("data", data );

        try {
            PrintStream out = new PrintStream(socket.getOutputStream());
            out.println(response);
            socket.close();  // Close the socket to terminate client
            ClientConnectManager.unregisterRobot(robotName); // Clean up map
        } catch (IOException e) {
            System.out.println("Quit message unable to send" + e);
            throw new RuntimeException(e);
        }
    }
}
