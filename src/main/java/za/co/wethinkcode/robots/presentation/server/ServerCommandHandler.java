package za.co.wethinkcode.robots.presentation.server;

import za.co.wethinkcode.robots.application.Commands.server.DumpCommand;
import za.co.wethinkcode.robots.application.Commands.server.RestoreCommand;
import za.co.wethinkcode.robots.application.Commands.server.RobotsCommand;
import za.co.wethinkcode.robots.application.Commands.server.SaveCommand;
import za.co.wethinkcode.robots.application.services.MultiServerEngine;
import za.co.wethinkcode.robots.presentation.server.console.MultiServers;
import za.co.wethinkcode.robots.domain.world.World;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Scanner;

public class ServerCommandHandler {
    
public static void handleCommands(Scanner scanner, World worldInstance, MultiServerEngine server, MultiServers servers) throws SQLException {
    while (true) {
        System.out.print("Server Command> ");

//            String command;
        String input;
//            String[] parts = input.split("\\s+");
        try {
            input = readUserInput(scanner);
        } catch (Exception e) {
            System.out.println("Input error, shutting down server: " + e.getMessage());
            break;
        }
        String[] parts = input.split("\\s+");
        String command = parts[0].toLowerCase();

        if (processQuitCommand(command, server)) {
            return;
        }

        processOtherCommands(command, input, worldInstance, servers);
    }
}

private static String readUserInput(Scanner scanner) {
    return scanner.nextLine().toLowerCase().trim();
}

private static boolean processQuitCommand(String command, MultiServerEngine server) {
    if (command.equals("quit") || command.equals("shutdown")) {
        System.out.println("Shutting down server...");
        server.broadcastMessage("quit");
        try {
            server.shutdown();
        } catch (IOException e) {
            System.out.println("Error shutting down: " + e.getMessage());
        }
        return true;
    }
    return false;
}

private static void processOtherCommands(String command, String input, World worldInstance, MultiServers servers) throws SQLException {
    switch (command) {
        case "dump":
            DumpCommand.getInstance().dump(worldInstance);
            break;
        case "robots":
            RobotsCommand.getInstance().printRobots(worldInstance);
            break;
        case "save":
            SaveCommand.getInstance().handleInput(input, servers);
            break;
        case "restore":
            RestoreCommand.getInstance().handleInput(input);
            break;
        default:
            System.out.println("Unknown command: " + command);
            break;
    }
}
}
