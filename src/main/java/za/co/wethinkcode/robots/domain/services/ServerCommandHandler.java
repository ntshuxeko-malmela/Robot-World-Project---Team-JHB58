package za.co.wethinkcode.robots.domain.services;

/**
 * Domain interface for processing server commands
 * This interface allows the domain to define the contract without depending on specific implementations
 */
public interface ServerCommandHandler {
    String processCommand(String command, String argument, int port, int width, int height, String obstacle);
}
