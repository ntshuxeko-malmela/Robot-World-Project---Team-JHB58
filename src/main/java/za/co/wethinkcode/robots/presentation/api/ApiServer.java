package za.co.wethinkcode.robots.presentation.api;

import com.google.gson.JsonObject;
import io.javalin.Javalin;
import io.javalin.plugin.bundled.CorsPluginConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.infrastructure.persistence.WorldDatabaseManager;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.infrastructure.config.Config;

/**
 * API server for Robot World.
 * Exposes REST endpoints for managing worlds and robots.
 */
public class ApiServer {

    private static final Logger logger = LoggerFactory.getLogger(ApiServer.class);

    private final Javalin server;
    private final WorldDatabaseManager worldDb;

    public ApiServer(String persistenceUnit) {
        System.out.println("=== API Server Starting ===");

        // ✅ Load config before anything else
        try {
            Config.loadConfig();
            System.out.printf("✅ Config loaded: WIDTH=%d, HEIGHT=%d, PORT=%d%n",
                    Config.WIDTH, Config.HEIGHT, Config.PORT);
        } catch (Exception e) {
            System.err.println("⚠️ Failed to load configuration: " + e.getMessage());
            e.printStackTrace();
            // Provide safe defaults to prevent crash
            Config.WIDTH = 200;
            Config.HEIGHT = 200;
        }

        // ✅ Initialize Javalin
        this.server = Javalin.create(config -> {
            config.bundledPlugins.enableCors(cors -> cors.addRule(CorsPluginConfig.CorsRule::anyHost));
        });

        System.out.println("worldDb reached ✅");
        this.worldDb = new WorldDatabaseManager(persistenceUnit);

        System.out.println("setupRoutes reached ✅");
        setupRoutes();

        System.out.println("initWorld reached ✅");
        initWorld();
        System.out.println("initWorld called ✅");
    }

    /**
     * Initializes a default world if none exist.
     */
    private void initWorld() {
        try {
            JsonObject current = worldDb.getCurrentWorld();

            if (current == null || !current.has("name")) {
                logger.info("No worlds found — creating default world...");
                System.out.println("No worlds found — creating default world...");

                // ✅ Config values are now loaded
                World defaultWorld = new World(false);
                defaultWorld.setName("DefaultWorld");
                System.out.println("DefaultWorld created with width=" + Config.WIDTH + ", height=" + Config.HEIGHT);

                // Add a test robot
                Robot defaultRobot = new Robot("TestBot", "soldier");
                defaultWorld.addRobot(defaultRobot);
                System.out.println("TestBot created");

                // Add a sample obstacle
                Obstacle defaultObstacle = new Obstacle(2, 2, 3, ObstacleType.MOUNTAIN);
                defaultObstacle.setWorld(defaultWorld);
                defaultWorld.getObstacleList().add(defaultObstacle);
                System.out.println("Obstacle created");

                // Save world to DB
                JsonObject savedJson = worldDb.saveWorld(defaultWorld, "DefaultWorld");
                System.out.println("World Saved: " + savedJson);

                logger.info("Default world created successfully.");
            } else {
                System.out.println("Existing world found: " + current.get("name").getAsString());
                logger.info("Loaded existing world from database.");
            }
        } catch (Exception e) {
            logger.error("Failed to initialize default world", e);
            throw new RuntimeException("Failed to initialize default world", e);
        }
    }

    /**
     * REST API route setup.
     */
    private void setupRoutes() {
        server.get("/world", ApiHandler.getCurrentWorld(worldDb));
        server.get("/world/{world}", ApiHandler.getWorldByName(worldDb));
        server.post("/robot/launch", ApiHandler.launchRobot(worldDb));

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                worldDb.close();
                logger.info("World database connection closed.");
            } catch (Exception ignored) {}
        }));
    }

    /**
     * Starts the server.
     */
    public void start(int port) {
        server.start(port);
        logger.info("Robot World API Server started on http://localhost:{}", port);
        System.out.println("Robot World API Server running on http://localhost:" + port);
        System.out.println("Try: curl http://localhost:" + port + "/world");
        System.out.println("Try: curl http://localhost:" + port + "/world/DefaultWorld");
    }

    public void stop() {
        server.stop();
        logger.info("Robot World API Server stopped.");
    }

    public WorldDatabaseManager getWorldDb() {
        return worldDb;
    }

    public static void main(String[] args) {
        System.out.println("Main method reached ✅");
        // ✅ Config loaded *before* world creation
        Config.loadConfig();

        ApiServer server1 = new ApiServer("robotWorldsPU");
        System.out.println("Server constructed ✅");
        server1.start(Config.PORT > 0 ? Config.PORT : 5050);
        System.out.println("Start method called ✅");
    }
}
