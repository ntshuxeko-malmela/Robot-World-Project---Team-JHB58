package za.co.wethinkcode.robots.infrastructure.server;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.presentation.server.RobotCommandHandler;
import za.co.wethinkcode.robots.presentation.server.ServerErrorHandler;
import za.co.wethinkcode.robots.presentation.server.ServerResponseFormatter;

import java.io.*;
import java.net.Socket;

public class ClientConnectionManager implements Runnable {
    private final Socket clientSocket;
    private final World world;
    private final RobotCommandHandler commandHandler;
    private final ServerEventNotifier notifier;

    public ClientConnectionManager(Socket clientSocket, World world, ServerEventNotifier notifier) {
        this.clientSocket = clientSocket;
        this.world = world;
        this.commandHandler = new RobotCommandHandler(world);
        this.notifier = notifier;
    }

    @Override
    public void run() {
        try (PrintStream out = new PrintStream(clientSocket.getOutputStream());
             BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()))) {
            String input;
            while ((input = in.readLine()) != null) {
                try {
                    JsonObject request = JsonParser.parseString(input).getAsJsonObject();
                    String robotName = request.get("robot").getAsString();
                    JsonObject response = commandHandler.processCommand(request, robotName);
                    out.println(response);
                    out.flush();
                    notifier.notifyEvent(robotName, response);
                } catch (Exception e) {
                    ServerErrorHandler.handleServerError(e, "Error processing client command");
                    out.println(ServerResponseFormatter.createErrorResponse("Invalid command: " + e.getMessage()));
                    out.flush();
                }
            }
        } catch (IOException e) {
            ServerErrorHandler.handleConnectionError(e, "Client connection error");
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                ServerErrorHandler.handleConnectionError(e, "Error closing client socket");
            }
        }
    }
}