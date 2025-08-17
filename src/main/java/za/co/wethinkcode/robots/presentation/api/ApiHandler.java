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

public class ApiHandler {
    private static IWorldDataAccess database = null;

    private static IWorldDataAccess getDatabase() {
        if (database == null) {
            database = new WorldDatabaseManager("robotWorldsPU");
        }
        return database;
    }

    /**
     * Allows tests to inject a mock database.
     */
    public static void setDatabase(IWorldDataAccess mockDb) {
        database = mockDb;
    }

    //scenario 1:get the current world(add interface things later)

    public static void getCurrentWorld(Context context){
        try {
            JsonObject worldJson = getDatabase().getCurrentWorld();
            if (worldJson != null) {
                context.json(worldJson);
            } else {
                context.status(HttpStatus.NOT_FOUND).json(createErrorResponse("No activeWorld found"));
            }
        }catch(Exception e){
                context.status(HttpStatus.INTERNAL_SERVER_ERROR).json(createErrorResponse("Failed to get current world: "+e.getMessage()));
            }
        }
        //scenario 2 get by name
     public static void getWorldByName( Context context){
        String name=context.pathParam("world");
        try{
            JsonObject worldJson =getDatabase().getWorldByName(name);
            if (worldJson!=null) {
                context.json(worldJson);
            }else{
                context.status(HttpStatus.NOT_FOUND).json(createErrorResponse("World "+name+" not found"));
            }
        } catch (Exception e) {
            context.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .json(createErrorResponse("Failed to get world: " + e.getMessage()));
        }
    }
    // add launch robot later here
    // Simplified Launch Robot API Handler - Add this method to your ApiHandler class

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

            // Get the actual World instance from MultiServers or create one
            World world = getOrCreateWorldInstance(currentWorldJson);
            if (world == null) {
                context.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .json(createLaunchErrorResponse("Failed to access world instance"));
                return;
            }

            // Check if robot name is already taken in this world
            if (isRobotInWorld(world, robotName)) {
                context.status(HttpStatus.CONFLICT)
                        .json(createLaunchErrorResponse("Robot name '" + robotName + "' is already taken"));
                return;
            }

            // Use the World's existing command handling system
            // The World class already handles launch commands through handleCommandAndGetResponse
            String commandResponse = world.handleCommandAndGetResponse(requestBody);

            // Parse the response from World
            JsonObject worldResponse = JsonParser.parseString(commandResponse).getAsJsonObject();

            // Check if launch was successful
            if ("OK".equals(worldResponse.get("result").getAsString())) {
                // Register robot with MultiServers if needed
                Robot launchedRobot = world.getCurrentRobot();
                if (launchedRobot != null) {
                    registerRobotWithServer(launchedRobot, world);
                }

                context.status(HttpStatus.OK).json(worldResponse);
            } else {
                // Launch failed - return the error from World
                context.status(HttpStatus.BAD_REQUEST).json(worldResponse);
            }

        } catch (Exception e) {
            context.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .json(createLaunchErrorResponse("Server error: " + e.getMessage()));
        }
    }

    // Helper method to check if robot already exists in world
    private static boolean isRobotInWorld(World world, String robotName) {
        return world.getRobots().stream()
                .anyMatch(robot -> robot.getName().equals(robotName));
    }

    // Helper method to get or create World instance
    private static World getOrCreateWorldInstance(JsonObject worldJson) {
        try {
            // This depends on how you manage World instances in MultiServers
            // Option 1: Get existing world from MultiServers
            return MultiServers.getServer().getWorld();

            // Option 2: Or create a new World instance based on JSON data
            // int width = worldJson.get("width").getAsInt();
            // int height = worldJson.get("height").getAsInt();
            // return new World(false, width, height, null);

        } catch (Exception e) {
            return null;
        }
    }

    // Helper method to register robot with server system
    private static void registerRobotWithServer(Robot robot, World world) {
        try {
            // Register with MultiServers or your server management system
            world.addRobot(robot);
        } catch (Exception e) {
            // Log error but don't fail the launch
            System.err.println("Failed to register robot with server: " + e.getMessage());
        }
    }

    // Simplified error response method
    private static JsonObject createLaunchErrorResponse(String message) {
        JsonObject response = new JsonObject();
        response.addProperty("result", "ERROR");

        JsonObject data = new JsonObject();
        data.addProperty("message", message);
        response.add("data", data);

        return response;
    }


    private static JsonObject createErrorResponse(String message) {
        JsonObject error = new JsonObject();
        error.addProperty("error", message);
        return error;
    }

    // Cleanup method to be called when server shuts down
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
