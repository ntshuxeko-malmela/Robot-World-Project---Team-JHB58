package za.co.wethinkcode.robots.infrastructure.config;

import com.google.gson.JsonObject;

/**
 * Handles environment-specific configuration overrides.
 */
public class EnvironmentConfigHandler {
    public static JsonObject getEnvironmentConfig(String environment, JsonObject baseConfig) {
        JsonObject envConfig = new JsonObject();
        envConfig.addProperty("hibernate.connection.url",
                environment.equals("test") ? "jdbc:sqlite:test_robot_worlds.db" : baseConfig.get("hibernate.connection.url").getAsString());
        return envConfig;
    }
}