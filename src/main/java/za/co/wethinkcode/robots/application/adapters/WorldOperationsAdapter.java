package za.co.wethinkcode.robots.application.adapters;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.interfaces.WorldOperations;
import za.co.wethinkcode.robots.domain.world.World;

public class WorldOperationsAdapter implements WorldOperations {
    private final World world;

    public WorldOperationsAdapter(World world) {
        this.world = world;
    }

    @Override
    public JsonObject executeRobotCommand(String robotName, String command, Object... args) {
        // Implement delegation logic as needed
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public JsonObject getRobotState(String robotName) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public JsonObject getAllRobots() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public JsonObject getWorldStatus() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public boolean isRobotExists(String robotName) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public JsonObject addRobot(String robotType, String robotName) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}

