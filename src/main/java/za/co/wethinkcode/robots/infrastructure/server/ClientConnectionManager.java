package za.co.wethinkcode.robots.infrastructure.server;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.presentation.server.ServerCommandHandler;
import za.co.wethinkcode.robots.presentation.server.ServerErrorHandler;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * Manages a single client connection, handling input/output and command processing.
 */
public class ClientConnectionManager implements Runnable {
    private final Socket clientSocket;
    private final World world;
    private final ServerCommandHandler commandHandler;
    private final ServerEventNotifier eventNotifier;

    public ClientConnectionManager(Socket clientSocket, World world, ServerCommandHandler commandHandler, ServerEventNotifier eventNotifier) {
        this.clientSocket = clientSocket;
        this.world = world;
        this.commandHandler = commandHandler;
        this.eventNotifier = eventNotifier;
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
             PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {

            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                try {
                    JsonObject request = JsonParser.parseString(inputLine).getAsJsonObject();
                    JsonObject response = commandHandler.handleCommand(request, world);
                    out.println(response.toString());
                } catch (Exception e) {
                    out.println(ServerErrorHandler.handleIOException(e, "client communication").toString());
                }
            }
        } catch (IOException e) {
            System.err.println("Client connection error: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                System.err.println("Error closing client socket: " + e.getMessage());
            }
        }
    }
}