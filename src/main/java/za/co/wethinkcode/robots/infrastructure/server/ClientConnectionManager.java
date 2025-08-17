package za.co.wethinkcode.robots.infrastructure.server;

import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.presentation.server.ServerCommandHandler;
import za.co.wethinkcode.robots.presentation.server.ServerResponseFormatter;
import za.co.wethinkcode.robots.presentation.server.ServerErrorHandler;
import za.co.wethinkcode.robots.presentation.server.ServerInputValidator;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import com.google.gson.JsonObject;

/**
 * Manages individual client connections to the server, handling command processing
 * and event notifications for a single connected client.
 * <p>
 * This class implements Runnable to handle each client connection in a separate thread,
 * processing incoming commands and sending responses and event notifications back to the client.
 * </p>
 */
public class ClientConnectionManager implements Runnable {
    private final Socket clientSocket;
    private final World world;
    private final ServerCommandHandler commandHandler;
    private final ServerEventNotifier eventNotifier;
    private BufferedReader in;
    private PrintWriter out;

    /**
     * Constructs a new ClientConnectionManager for a client socket.
     * @param clientSocket The client's socket connection
     * @param world The game world instance
     * @param commandHandler The command handler for processing requests
     * @param eventNotifier The event notifier for broadcasting game events
     */
    public ClientConnectionManager(Socket clientSocket, World world, ServerCommandHandler commandHandler, ServerEventNotifier eventNotifier) {
        this.clientSocket = clientSocket;
        this.world = world;
        this.commandHandler = commandHandler;
        this.eventNotifier = eventNotifier;
    }

    /**
     * Main execution method for the client connection thread.
     * <p>
     * Sets up input/output streams, registers for event notifications,
     * and processes incoming commands until the connection is closed.
     * </p>
     */
    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            out = new PrintWriter(clientSocket.getOutputStream(), true);

            // Register client as an event listener
            eventNotifier.registerListener(new ServerEventNotifier.RobotEventListener() {
                @Override
                public void onPositionChange(String robotName, int oldX, int oldY, int newX, int newY) {
                    sendEvent("Position changed for " + robotName + ": (" + oldX + "," + oldY + ") to (" + newX + "," + newY + ")");
                }

                @Override
                public void onStatusChange(String robotName, String oldStatus, String newStatus) {
                    sendEvent("Status changed for " + robotName + ": " + oldStatus + " to " + newStatus);
                }

                @Override
                public void onShieldsChange(String robotName, int oldShields, int newShields) {
                    sendEvent("Shields changed for " + robotName + ": " + oldShields + " to " + newShields);
                }

                @Override
                public void onShotsChange(String robotName, int oldShots, int newShots) {
                    sendEvent("Shots changed for " + robotName + ": " + oldShots + " to " + newShots);
                }

                private void sendEvent(String message) {
                    JsonObject eventResponse = ServerResponseFormatter.createSuccessResponse(new JsonObject(), message);
                    out.println(eventResponse.toString());
                }
            });

            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                try {
                    if (ServerInputValidator.validateCommand(inputLine)) {
                        String response = commandHandler.handleCommand(inputLine);
                        out.println(response);
                    }
                } catch (IllegalArgumentException e) {
                    out.println(ServerErrorHandler.handleInvalidCommand(e).toString());
                }
            }
        } catch (IOException e) {
            out.println(ServerErrorHandler.handleIOException(e, "client communication").toString());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                System.err.println("Error closing client socket: " + e.getMessage());
            }
        }
    }
}