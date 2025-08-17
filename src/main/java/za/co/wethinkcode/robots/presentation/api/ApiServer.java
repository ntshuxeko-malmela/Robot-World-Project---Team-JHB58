package za.co.wethinkcode.robots.presentation.api;

import io.javalin.Javalin;
import io.javalin.http.ContentType;

/**
 * Starts and manages the RobotWorld API server using Javalin.
 * <p>
 * Exposes endpoints for fetching world data and launching robots, and ensures
 * JSON responses are returned for all requests.
 */
public class ApiServer {
    private final Javalin server;

    /**
     * Constructs the API server and configures default JSON response settings.
     * Sets up routes for world retrieval and robot launch operations.
     */
    public ApiServer() {
        this.server = Javalin.create(config -> {
            config.http.defaultContentType = ContentType.JSON;
            // Enable developer logging if needed
            // config.plugins.enableDevLogging();
        });

        setupRoutes();
    }

    /**
     * Sets up the API routes for the server.
     * <ul>
     *     <li>GET /world - Retrieve the current active world</li>
     *     <li>GET /world/{world} - Retrieve a world by name</li>
     *     <li>POST /robot/{name} - Launch a robot with the specified name</li>
     * </ul>
     * Also adds a shutdown hook to clean up resources when the JVM exits.
     */
    private void setupRoutes() {
        this.server.get("/world", ApiHandler::getCurrentWorld);
        this.server.get("/world/{world}", ApiHandler::getWorldByName);
        this.server.post("/robot/{name}", ApiHandler::launchRobot);

        // Add shutdown hook for cleanup
        Runtime.getRuntime().addShutdownHook(new Thread(ApiHandler::close));
    }

    /**
     * Starts the API server on the specified port.
     *
     * @param port TCP port to listen on
     */
    public void start(int port) {
        this.server.start(port);
    }

    /**
     * Stops the API server.
     */
    public void stop() {
        this.server.stop();
    }

    /**
     * Entry point for running the API server.
     *
     * @param args Command-line arguments (not used)
     */
    public static void main(String[] args) {
        ApiServer api = new ApiServer();
        api.start(5050);
    }
}
