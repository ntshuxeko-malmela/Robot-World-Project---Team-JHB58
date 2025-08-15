package za.co.wethinkcode.robots.application.dto;

/**
 * Data Transfer Object for server command requests
 */
public class ServerCommandRequest {
    private final String command;
    private final String argument;
    private final int port;
    private final int width;
    private final int height;
    private final String obstacle;

    public ServerCommandRequest(String command, String argument, int port, int width, int height, String obstacle) {
        this.command = command;
        this.argument = argument;
        this.port = port;
        this.width = width;
        this.height = height;
        this.obstacle = obstacle;
    }

    public String getCommand() {
        return command;
    }

    public String getArgument() {
        return argument;
    }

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
