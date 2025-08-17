package za.co.wethinkcode.robots.infrastructure.config;

import com.google.gson.JsonObject;

/**
 * Manages environment-specific configuration overrides for the application.
 * <p>
 * This utility class provides methods to modify configuration settings
 * based on the current runtime environment (e.g., test, production).
 * </p>
 */
public class EnvironmentConfigHandler {
    /**
     * Generates environment-specific configuration by applying overrides to the base configuration.
     *
     * @param environment The target environment (e.g., "test" for test environment)
     * @param baseConfig The base JsonObject configuration to override
     * @return JsonObject containing the environment-specific configuration
     *
     * @implNote Currently only overrides the database URL for test environment
     * @implNote For non-test environments, returns the base configuration values
     */
    public static JsonObject getEnvironmentConfig(String environment, JsonObject baseConfig) {
        JsonObject envConfig = new JsonObject();
        envConfig.addProperty("hibernate.connection.url",
                environment.equals("test") ? "jdbc:sqlite:test_robot_worlds.db" : baseConfig.get("hibernate.connection.url").getAsString());
        return envConfig;
    }
}
