package za.co.wethinkcode.robots.presentation.api;

import io.javalin.Javalin;
import io.javalin.plugin.bundled.CorsPluginConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.infrastructure.persistence.WorldDatabaseManager;
import za.co.wethinkcode.robots.domain.world.World;

/**
 * API server for Robot World.
 * Exposes REST endpoints for managing worlds and robots.
 *
 * <p>This class initializes Javalin, sets up routes, enables CORS,
 * initializes the database with a default world if none exists,
 * and provides access to the WorldDatabaseManager for testing purposes.</p>
 */
public class ApiServer {

    private static final Logger logger = LoggerFactory.getLogger(ApiServer.class);

    /** Javalin instance for handling HTTP requests */
    private final Javalin server;

    /** Database manager for persisting and retrieving worlds */
    private final WorldDatabaseManager worldDb;

    /**
     * Constructs the API server with the specified persistence unit.
     * Sets up Javalin with CORS enabled, routes defined, and
     * ensures a default world exists in the database.
     *
     * @param persistenceUnit the persistence unit name, e.g., "robotWorldsPU" or "robotWorldsTestPU"
     */
    public ApiServer(String persistenceUnit) {
        // Initialize Javalin with CORS enabled
        this.server = Javalin.create(config -> {
            config.bundledPlugins.enableCors(cors -> cors.addRule(CorsPluginConfig.CorsRule::anyHost));
        });

        // Initialize database manager with persistence unit
        this.worldDb = new WorldDatabaseManager(persistenceUnit);

        // Setup REST API routes
        setupRoutes();

        // Initialize default world if none exists
        initWorld();
    }

    /**
     * Initializes the default world if no world exists in the database.
     * Ensures the world has at least one robot and one obstacle.
     */
    private void initWorld() {
        try {
            if (worldDb.getCurrentWorld() == null) {
                logger.info("No worlds found — creating default world...");

                // Step 1: Create a new world without GUI
                World defaultWorld = new World(false);
                defaultWorld.setName("DefaultWorld");

                // Step 2: Add a default robot
                Robot defaultRobot = new Robot("TestBot", "soldier");
                defaultWorld.addRobot(defaultRobot);

                // Step 3: Add a sample obstacle
                Obstacle defaultObstacle = new Obstacle(2, 2, 3, ObstacleType.MOUNTAIN);
                defaultObstacle.setWorld(defaultWorld);
                defaultWorld.getObstacleList().add(defaultObstacle);

                // Step 4: Persist the world to the database
                worldDb.saveWorld(defaultWorld, "DefaultWorld");

                logger.info("Default world created successfully.");
            } else {
                logger.info("Loaded existing world from database.");
            }
        } catch (Exception e) {
            logger.error("Failed to initialize default world", e);
            throw new RuntimeException("Failed to initialize default world", e);
        }
    }

    /**
     * Sets up REST API routes for retrieving worlds and launching robots.
     */
    private void setupRoutes() {
        server.get("/world", ApiHandler.getCurrentWorld(worldDb));
        server.get("/world/{world}", ApiHandler.getWorldByName(worldDb));
        server.post("/robot/launch", ApiHandler.launchRobot(worldDb));

        // Graceful shutdown: close DB when JVM exits
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                worldDb.close();
                logger.info("World database connection closed.");
            } catch (Exception ignored) {}
        }));
    }

    /**
     * Starts the API server on the specified port.
     *
     * @param port The port number to listen on.
     */
    public void start(int port) {
        server.start(port);
        logger.info("Robot World API Server started on http://localhost:{}", port);
        System.out.println("Robot World API Server running on http://localhost:" + port);
        System.out.println("Try: curl http://localhost:" + port + "/world");
    }

    /**
     * Stops the API server.
     */
    public void stop() {
        server.stop();
        logger.info("Robot World API Server stopped.");
    }

    /**
     * Returns the WorldDatabaseManager for testing purposes.
     *
     * @return WorldDatabaseManager instance
     */
    public WorldDatabaseManager getWorldDb() {
        return worldDb;
    }

    /**
     * Main entry point for the API server.
     * Starts the server on the default port 5050.
     *
     * @param args Command-line arguments
     */
    public static void main(String[] args) {
        new ApiServer("robotWorldsPU").start(5050);
    }
}
