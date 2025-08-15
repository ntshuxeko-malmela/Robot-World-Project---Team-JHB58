package za.co.wethinkcode.robots.domain.services;

/**
 * Domain service for handling server commands
 * Follows dependency flow: presentation -> domain -> application -> infrastructure
 * This class only depends on domain interfaces, following dependency inversion principle
 */
public class ServerCommandDomainService {
    private final int port;
    private final int width;
    private final int height;
    private final String obstacle;
    private final ServerCommandHandler commandHandler;

    public ServerCommandDomainService(int port, int width, int height, String obstacle, ServerCommandHandler commandHandler) {
        this.port = port;
        this.width = width;
        this.height = height;
        this.obstacle = obstacle;
        this.commandHandler = commandHandler;
    }

    /**
     * Processes a server command by delegating to the injected command handler
     */
    public String processCommand(String command) {
        return processCommand(command, null);
    }

    /**
     * Processes a server command with an argument by delegating to the injected command handler
     */
    public String processCommand(String command, String argument) {
        try {
            return commandHandler.processCommand(command, argument, port, width, height, obstacle);
        } catch (Exception e) {
            return "Error processing command: " + e.getMessage();
        }
    }

    // Getters for the configuration
    public int getPort() {
        return port;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public String getObstacle() {
        return obstacle;
    }
}
