package za.co.wethinkcode.robots.presentation.api;

import io.javalin.Javalin;
import io.javalin.http.ContentType;

public class ApiServer {
    private final Javalin server;

    public ApiServer() {
        this.server = Javalin.create(config -> {
            config.http.defaultContentType = ContentType.JSON;
//            config.plugins.enableDevLogging();
        });

        setupRoutes();
    }

    private void setupRoutes() {
        this.server.get("/world", ApiHandler::getCurrentWorld);
        this.server.get("/world/{world}", ApiHandler::getWorldByName);
        this.server.post("/robot/{name}", ApiHandler::launchRobot);

        // Add shutdown hook for cleanup
        Runtime.getRuntime().addShutdownHook(new Thread(ApiHandler::close));
    }

    public void start(int port) {
        this.server.start(port);
    }

    public void stop() {
        this.server.stop();
    }

    public static void main(String[] args) {
        ApiServer api = new ApiServer();
        api.start(5050);
    }
}