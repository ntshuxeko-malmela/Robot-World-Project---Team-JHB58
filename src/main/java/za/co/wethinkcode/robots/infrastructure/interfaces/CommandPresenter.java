package za.co.wethinkcode.robots.infrastructure.interfaces;

/**
 * Infrastructure interface for command presentation
 * This allows infrastructure to provide implementations without depending on presentation layer
 */
public interface CommandPresenter {
    String processCommand(String command);
    String processCommand(String command, String argument);
}
