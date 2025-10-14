package za.co.wethinkcode.robots.presentation.api;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.http.NotFoundResponse;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.application.Commands.robot.LaunchCommand;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.infrastructure.persistence.WorldDatabaseManager;

import java.util.List;

/**
 * Handles HTTP API requests for the Robot World application.
 * <p>
 * This class provides endpoints for:
 * <ul>
 *   <li>Fetching the most recent world from the database</li>
 *   <li>Fetching a specific world by name</li>
 *   <li>Launching new robots into the current world</li>
 * </ul>
 * It communicates with {@link WorldDatabaseManager} for persistence
 * and uses {@link Command} implementations such as {@link LaunchCommand}
 * to modify the world.
 * </p>
 */
public class ApiHandler {

    /** Shared Gson instance for JSON parsing */
    private static final Gson gson = new Gson();

    /**
     * Handles the GET /world endpoint.
     * <p>
     * Fetches the most recent world from the database and returns it as JSON.
     * If no world is found, a 404 error is thrown.
     * </p>
     *
     * @param db the {@link WorldDatabaseManager} used to access the database
     * @return a {@link Handler} that responds with the current world JSON
     */
    public static Handler getCurrentWorld(WorldDatabaseManager db) {
        return ctx -> {
            System.out.println("➡️ [API] /world endpoint reached.");

            // Retrieve the most recent world JSON from the database
            JsonObject worldJson = db.getCurrentWorld();

            // Check for missing worlds
            if (worldJson == null) {
                System.err.println("❌ No world found in database.");
                throw new NotFoundResponse("No worlds found");
            }

            // Log and return retrieved world as JSON
            System.out.println("✅ Current world: " + worldJson);
            ctx.contentType("application/json").result(worldJson.toString());
        };
    }

    /**
     * Handles the GET /world/{world} endpoint.
     * <p>
     * Fetches a world by its name and returns it as JSON.
     * If the world does not exist, it throws a 404 Not Found response.
     * </p>
     *
     * @param db the {@link WorldDatabaseManager} used to access the database
     * @return a {@link Handler} that responds with the requested world JSON
     */
    public static Handler getWorldByName(WorldDatabaseManager db) {
        return ctx -> {
            String name = ctx.pathParam("world");
            System.out.println("➡️ [API] /world/" + name + " endpoint reached.");

            // Retrieve the world JSON by name
            JsonObject worldJson = db.getWorldByName(name);

            // Validate existence
            if (worldJson == null) {
                System.err.println("❌ World not found: " + name);
                throw new NotFoundResponse("World not found: " + name);
            }

            // Respond safely
            System.out.println("✅ Found world: " + worldJson);
            ctx.contentType("application/json").result(worldJson.toString());
        };
    }

    /**
     * Handles the POST /robot/launch endpoint.
     * <p>
     * Launches a new robot into the current world using {@link LaunchCommand}.
     * Steps:
     * <ul>
     *   <li>Parses JSON body for robot name and type</li>
     *   <li>Loads the latest world from the database</li>
     *   <li>Executes the launch command</li>
     *   <li>Persists the updated world if successful</li>
     * </ul>
     * Responds with:
     * <ul>
     *   <li>HTTP 201 for successful launch</li>
     *   <li>HTTP 400 for invalid data or duplicate names</li>
     * </ul>
     *
     * Example request:
     * <pre>
     * POST /robot/launch
     * Content-Type: application/json
     * {
     *   "name": "TestBot",
     *   "type": "soldier"
     * }
     * </pre>
     *
     * @param db the {@link WorldDatabaseManager} used to access and persist the world
     * @return a {@link Handler} that handles robot launching
     */
    public static Handler launchRobot(WorldDatabaseManager db) {
        return ctx -> {
            System.out.println("➡️ [API] /robot/launch endpoint reached.");

            JsonObject body;
            try {
                // Parse JSON manually to avoid Gson mapping errors
                body = gson.fromJson(ctx.body(), JsonObject.class);
            } catch (Exception e) {
                System.err.println("❌ Invalid JSON body: " + e.getMessage());
                ctx.status(400).json(new JsonObjectBuilder()
                        .add("result", "ERROR")
                        .add("message", "Invalid JSON body.")
                        .build());
                return;
            }

            // Extract robot name and type safely
            String robotName = body.has("name") ? body.get("name").getAsString() : "DefaultBot";
            String robotType = body.has("type") ? body.get("type").getAsString() : "soldier";
            System.out.println("🚀 Launching robot: " + robotName + " (" + robotType + ")");

            // Load the current world state from DB
            JsonObject currentWorldJson = db.getCurrentWorld();
            if (currentWorldJson == null) {
                throw new NotFoundResponse("No current world found.");
            }

            var pair = db.loadWorld(currentWorldJson.get("name").getAsString());
            if (pair == null || pair.getFirst() == null) {
                throw new NotFoundResponse("Failed to load current world state.");
            }

            World currentWorld = pair.getFirst();

            System.out.println("✅ Current world: " + currentWorld.getName());

            // Check if a robot with this name already exists
            List<Robot> robots = currentWorld.getRobots();

            for (Robot robot : robots) {
                if (robot.getName().equals(robotName)) {
                    System.err.println("❌ Robot name already taken: " + robotName);
                    JsonObject error = new JsonObject();
                    error.addProperty("result", "ERROR");
                    error.addProperty("message", "Too many of you in this world");
                    ctx.status(400).contentType("application/json").result(error.toString());
                    return;
                }
            }

            // Build LaunchCommand arguments
            JsonArray argsJson = new JsonArray();
            argsJson.add(robotName);
            argsJson.add(robotType);
            argsJson.add(currentWorld.findRandomOpenPosition().toString());

            Command launchCommand = LaunchCommand.getInstance(robotName, argsJson);
            JsonObject result = launchCommand.execute(currentWorld);

            // Save updated world if launch succeeded
            if (result != null && "OK".equals(result.get("result").getAsString())) {
                db.saveWorld(currentWorld, currentWorld.getName());
                System.out.println("✅ Robot launched successfully and world persisted.");
                ctx.status(201).contentType("application/json").result(result.toString());
            } else {
                // Handle failed launch (duplicate, invalid, etc.)
                System.err.println("❌ Launch failed: " + result);
                ctx.status(400).contentType("application/json").result(result.toString());
            }
        };
    }

    /**
     * Small helper builder for creating JSON responses fluently.
     */
    private static class JsonObjectBuilder {
        private final JsonObject json = new JsonObject();

        public JsonObjectBuilder add(String key, String value) {
            json.addProperty(key, value);
            return this;
        }

        public JsonObject build() {
            return json;
        }
    }
}
