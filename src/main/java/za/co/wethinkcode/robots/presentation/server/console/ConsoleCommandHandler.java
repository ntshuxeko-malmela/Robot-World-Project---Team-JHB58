package za.co.wethinkcode.robots.presentation.server.console;

import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.infrastructure.persistence.WorldRepository;
import za.co.wethinkcode.robots.infrastructure.persistence.DatabaseConnectionManager;
import za.co.wethinkcode.robots.presentation.server.ServerErrorHandler;
import za.co.wethinkcode.robots.presentation.server.ServerInputValidator;
import za.co.wethinkcode.robots.presentation.server.ServerResponseFormatter;

public class ConsoleCommandHandler {
    private final World world;
    private final WorldRepository worldRepository;

    public ConsoleCommandHandler(World world) {
        this.world = world;
        this.worldRepository = new WorldRepository(new DatabaseConnectionManager());
    }

    public String processCommand(String input) {
        try {
            ServerInputValidator.validateServerCommand(input);
            String[] parts = input.trim().toLowerCase().split("\\s+");
            String command = parts[0];

            switch (command) {
                case "dump":
                    return ConsoleDisplayFormatter.formatDump(world);
                case "robots":
                    return ConsoleDisplayFormatter.formatRobots(world.getRobots());
                case "save":
                    String saveWorldName = parts[1];
                    worldRepository.saveWorld(world, saveWorldName);
                    return ServerResponseFormatter.formatConsoleResponse("OK", "World '" + saveWorldName + "' saved successfully");
                case "restore":
                    String restoreWorldName = parts[1];
                    World loadedWorld = worldRepository.loadWorld(restoreWorldName);
                    if (loadedWorld != null) {
                        world.getRobots().clear();
                        world.getRobots().addAll(loadedWorld.getRobots());
                        return ServerResponseFormatter.formatConsoleResponse("OK", "World '" + restoreWorldName + "' loaded successfully");
                    } else {
                        return ServerResponseFormatter.formatConsoleResponse("ERROR", "World '" + restoreWorldName + "' not found");
                    }
                default:
                    return ServerResponseFormatter.formatConsoleResponse("ERROR", "Unknown command: " + command);
            }
        } catch (Exception e) {
            ServerErrorHandler.handleServerError(e, "Error processing console command");
            return ServerResponseFormatter.formatConsoleResponse("ERROR", e.getMessage());
        }
    }
}