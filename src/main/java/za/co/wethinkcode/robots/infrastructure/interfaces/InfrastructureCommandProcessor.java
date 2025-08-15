package za.co.wethinkcode.robots.infrastructure.interfaces;

/**
 * Infrastructure interface for command processing
 * This allows infrastructure to define its own contracts without depending on outer layers
 */
public interface InfrastructureCommandProcessor {
    String executeCommand(String command, String argument, int port, int width, int height, String obstacle);
}
