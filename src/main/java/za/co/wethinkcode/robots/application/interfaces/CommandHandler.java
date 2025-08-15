package za.co.wethinkcode.robots.application.interfaces;

/**
 * Application layer interface for command handling
 * This prevents the application layer from depending on domain interfaces
 */
public interface CommandHandler {
    String processCommand(String command, String argument, int port, int width, int height, String obstacle);
}
