package za.co.wethinkcode.robots.presentation.api;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.javalin.http.Context;

import io.javalin.http.HttpStatus;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.IWorldDataAccess;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.infrastructure.persistence.WorldDatabaseManager;
import za.co.wethinkcode.robots.presentation.server.console.MultiServers;

import java.sql.SQLException;

/**
 * Handles API requests related to RobotWorld operations.
 * <p>
 * Provides endpoints for fetching worlds and launching robots, with proper JSON responses.
 */
public class ApiHandler {
    private static IWorldDataAccess database = null;

    /**
     * Returns the current database instance or initializes it if null.
     *
     * @return IWorldDataAccess instance
     */
    private static IWorldDataAccess getDatabase() {
        if (database == null) {
            database = new WorldDatabaseManager("robotWorldsPU");
        }
        return database;
    }

    /**
     * Allows tests to inject a mock database.
     *
     * @param mockDb Mock database instance to use
     */
    public static void setDatabase(IWorldDataAccess mockDb) {
        database = mockDb;
    }

    /**
     * Retrieves the current active world from the database and returns it as JSON.
     *
     * @param context Javalin HTTP context for the request/response
     */
    public static void getCurrentWorld(Context context) {
        try {
            JsonObject worldJson = getDatabase().getCurrentWorld();
            if (worldJson != null) {
                context.json(worldJson);
            } else {
                context.status(HttpStatus.NOT_FOUND).json(createErrorResponse("No activeWorld found"));
            }
        } catch (Exception e) {
            context.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .json(createErrorResponse("Failed to get current world: " + e.getMessage()));
        }
    }

    /**
     * Retrieves a world by name from the database and returns it as JSON.
     *
     * @param context Javalin HTTP context for the request/response
     */
    public static void getWorldByName(Context context) {
        String name = context.pathParam("world");
        try {
            JsonObject worldJson = getDatabase().getWorldByName(name);
            if (worldJson != null) {
                context.json(worldJson);
            } else {
                context.status(HttpStatus.NOT_FOUND).json(createErrorResponse("World " + name + " not found"));
            }
        } catch (Exception e) {
            context.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .json(createErrorResponse("Failed to get world: " + e.getMessage()));
        }
    }

    /**
     * Handles the launch robot API request.
     * <p>
     * Validates robot name, ensures world exists, executes the launch command,
     * and returns the JSON response from the World.
     *
     * @param context Javalin HTTP context for the request/response
     */
    public static void launchRobot(Context context) {
        String robotName = context.pathParam("name");

        try {
            // Parse the JSON request body
            String requestBody = context.body();
            JsonObject requestJson = JsonParser.parseString(requestBody).getAsJsonObject();

            // Get current world from database
            JsonObject currentWorldJson = getDatabase().getCurrentWorld();
            if (currentWorldJson == null) {
                context.status(HttpStatus.SERVICE_UNAVAILABLE)
                        .json(createLaunchErrorResponse("No active world available"));
                return;
            }

            // Get or create World instance
            World world = getOrCreateWorldInstance(currentWorldJson);
            if (world == null) {
                context.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .json(createLaunchErrorResponse("Failed to access world instance"));
                return;
            }

            // Check if robot name is already taken
            if (isRobotInWorld(world, robotName)) {
                context.status(HttpStatus.CONFLICT)
                        .json(createLaunchErrorResponse("Robot name '" + robotName + "' is already taken"));
                return;
            }

            // Execute the world's command handling for launch
            String commandResponse = world.handleCommandAndGetResponse(requestBody);

            // Parse and return response
            JsonObject worldResponse = JsonParser.parseString(commandResponse).getAsJsonObject();
            if ("OK".equals(worldResponse.get("result").getAsString())) {
                Robot launchedRobot = world.getCurrentRobot();
                if (launchedRobot != null) {
                    registerRobotWithServer(launchedRobot, world);
                }
                context.status(HttpStatus.OK).json(worldResponse);
            } else {
                context.status(HttpStatus.BAD_REQUEST).json(worldResponse);
            }

        } catch (Exception e) {
            context.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .json(createLaunchErrorResponse("Server error: " + e.getMessage()));
        }
    }

    /** Checks if a robot with the given name exists in the world. */
    private static boolean isRobotInWorld(World world, String robotName) {
        return world.getRobots().stream()
                .anyMatch(robot -> robot.getName().equals(robotName));
    }

    /** Retrieves an existing world instance or creates a new one based on JSON data. */
    private static World getOrCreateWorldInstance(JsonObject worldJson) {
        try {
            return MultiServers.getServer().getWorld();
        } catch (Exception e) {
            return null;
        }
    }

    /** Registers a robot in the server/world management system. */
    private static void registerRobotWithServer(Robot robot, World world) {
        try {
            world.addRobot(robot);
        } catch (Exception e) {
            System.err.println("Failed to register robot with server: " + e.getMessage());
        }
    }

    /** Builds a standardized JSON response for launch errors. */
    private static JsonObject createLaunchErrorResponse(String message) {
        JsonObject response = new JsonObject();
        response.addProperty("result", "ERROR");

        JsonObject data = new JsonObject();
        data.addProperty("message", message);
        response.add("data", data);

        return response;
    }

    /** Builds a standardized JSON response for generic errors. */
    private static JsonObject createErrorResponse(String message) {
        JsonObject error = new JsonObject();
        error.addProperty("error", message);
        return error;
    }

    /** Cleans up resources such as the database connection when the server shuts down. */
    public static void close() {
        try {
            if (database != null) {
                database.close();
            }
        } catch (Exception e) {
            System.err.println("Failed to close database: " + e.getMessage());
        }
    }
}
