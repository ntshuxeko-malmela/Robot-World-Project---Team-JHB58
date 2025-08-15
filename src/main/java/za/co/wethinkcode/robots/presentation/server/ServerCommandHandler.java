package za.co.wethinkcode.robots.presentation.server;

import za.co.wethinkcode.robots.application.services.MultiServerEngine;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.presentation.server.console.ConsoleCommandHandler;
import za.co.wethinkcode.robots.presentation.server.console.MultiServers;

import java.util.Scanner;

public class ServerCommandHandler {
    private final ConsoleCommandHandler consoleHandler;
    private final MultiServerEngine server;
    private final MultiServers servers;

    public ServerCommandHandler(World world, MultiServerEngine server, MultiServers servers) {
        this.consoleHandler = new ConsoleCommandHandler(world);
        this.server = server;
        this.servers = servers;
    }

    public void handleCommands(Scanner scanner) {
        while (true) {
            ServerPromptHelper.printPrompt(servers.isUnitTestMode());
            try {
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    continue;
                }
                String response = consoleHandler.processCommand(input);
                System.out.println(response);
                if (input.equalsIgnoreCase("quit") || input.equalsIgnoreCase("shutdown")) {
                    server.broadcastMessage("quit");
                    server.shutdown();
                    return;
                }
            } catch (Exception e) {
                ServerErrorHandler.handleServerError(e, "Input error");
            }
        }
    }
}