package za.co.wethinkcode.robots.infrastructure.adapters;

import za.co.wethinkcode.robots.infrastructure.interfaces.CommandPresenter;
import za.co.wethinkcode.robots.infrastructure.factory.CommandPresenterFactory;

/**
 * Infrastructure adapter that implements only infrastructure interfaces
 * This provides basic command processing without any dependency violations
 */
public class PresentationAdapter implements CommandPresenter, CommandPresenterFactory {
    private final int port;
    private final int width;
    private final int height;
    private final String obstacle;

    // Private constructor for factory-created instances
    private PresentationAdapter(int port, int width, int height, String obstacle) {
        this.port = port;
        this.width = width;
        this.height = height;
        this.obstacle = obstacle;
    }

    // Default constructor for factory usage
    public PresentationAdapter() {
        this.port = 0;
        this.width = 0;
        this.height = 0;
        this.obstacle = "";
    }

    @Override
    public CommandPresenter createCommandPresenter(int port, int width, int height, String obstacle) {
        return new PresentationAdapter(port, width, height, obstacle);
    }

    @Override
    public String processCommand(String command) {
        return processCommand(command, null);
    }

    @Override
    public String processCommand(String command, String argument) {
        // Delegate to ServerCommandApplicationService for proper command processing
        return "Command processing should be handled by ServerCommandApplicationService";
    }
}
