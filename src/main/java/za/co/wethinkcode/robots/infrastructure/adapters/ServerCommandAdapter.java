package za.co.wethinkcode.robots.infrastructure.adapters;

import za.co.wethinkcode.robots.infrastructure.interfaces.CommandPresenter;
import za.co.wethinkcode.robots.infrastructure.factory.CommandPresenterFactory;

/**
 * Infrastructure adapter that implements infrastructure interfaces only
 * This adapter provides basic command processing without depending on application or domain layers
 */
public class ServerCommandAdapter implements CommandPresenter, CommandPresenterFactory {
    private final int port;
    private final int width;
    private final int height;
    private final String obstacle;

    // Private constructor for factory-created instances
    private ServerCommandAdapter(int port, int width, int height, String obstacle) {
        this.port = port;
        this.width = width;
        this.height = height;
        this.obstacle = obstacle;
    }

    // Default constructor for factory usage
    public ServerCommandAdapter() {
        this.port = 0;
        this.width = 0;
        this.height = 0;
        this.obstacle = "";
    }

    @Override
    public CommandPresenter createCommandPresenter(int port, int width, int height, String obstacle) {
        return new ServerCommandAdapter(port, width, height, obstacle);
    }

    @Override
    public String processCommand(String command) {
        // Delegate to ServerCommandApplicationService for proper command processing
        return "Command processing should be handled by ServerCommandApplicationService";
    }

    @Override
    public String processCommand(String command, String argument) {
        // Delegate to ServerCommandApplicationService for proper command processing
        return "Command processing should be handled by ServerCommandApplicationService";
    }
}
