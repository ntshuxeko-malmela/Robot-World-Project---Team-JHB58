package za.co.wethinkcode.robots.presentation.api;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.http.NotFoundResponse;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import za.co.wethinkcode.robots.application.Commands.robot.LaunchCommand;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.infrastructure.persistence.WorldDatabaseManager;
import za.co.wethinkcode.robots.application.Commands.Command;

/**
 * Handles HTTP API requests for the robot world.
 * Provides endpoints for retrieving worlds and launching robots.
 */
public class ApiHandler {

    /**
     * Gets the currently active world as JSON.
     *
     * @param db World database manager
     * @return Javalin Handler
     */
    public static Handler getCurrentWorld(WorldDatabaseManager db) {
        return ctx -> {
            JsonObject worldJson = db.getCurrentWorld();
            if (worldJson == null) throw new NotFoundResponse("No worlds found");
            ctx.json(worldJson);
        };
    }

    /**
     * Gets a named world as JSON.
     *
     * @param db World database manager
     * @return Javalin Handler
     */
    public static Handler getWorldByName(WorldDatabaseManager db) {
        return ctx -> {
            String name = ctx.pathParam("world");
            JsonObject worldJson = db.getWorldByName(name);
            if (worldJson == null) throw new NotFoundResponse("World not found: " + name);
            ctx.json(worldJson);
        };
    }

    /**
     * Launches a robot in the current world using {@link LaunchCommand}.
     * <p>
     * This handler validates that the robot name is unique in the current world.
     * If successful, it persists the world and returns HTTP 201.
     * If the name is already taken, it returns HTTP 400 with the error message.
     * </p>
     *
     * @param db World database manager
     * @return Javalin Handler
     */
    public static Handler launchRobot(WorldDatabaseManager db) {
        return ctx -> {
            // Parse request body
            JsonObject body = ctx.bodyAsClass(JsonObject.class);

            // Load current world safely
            var pair = db.loadWorld(db.getCurrentWorld().get("name").getAsString());
            if (pair == null || pair.getFirst() == null) {
                throw new NotFoundResponse("Current world not found");
            }
            World currentWorld = pair.getFirst();

            // Extract robot name and type
            String robotName = body.has("robotName") ? body.get("robotName").getAsString() : "DefaultRobot";
            String robotType = body.has("robotType") ? body.get("robotType").getAsString() : "soldier";

            // Prepare LaunchCommand arguments as JsonArray
            JsonArray argsJson = new JsonArray();
            argsJson.add(robotName);
            argsJson.add(robotType);

            // Use singleton getInstance to get LaunchCommand
            Command launchCommand = LaunchCommand.getInstance(robotName, argsJson);

            // Execute the launch command
            JsonObject result = launchCommand.execute(currentWorld);

            // Persist world if launch succeeded
            if ("OK".equals(result.get("result").getAsString())) {
                db.saveWorld(currentWorld, currentWorld.getName());
                ctx.status(201).json(result);
            } else {
                // Name taken or other launch failure
                ctx.status(400).json(result);
            }
        };
    }
}
