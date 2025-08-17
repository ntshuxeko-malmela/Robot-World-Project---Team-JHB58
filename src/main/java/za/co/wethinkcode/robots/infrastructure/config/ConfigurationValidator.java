package za.co.wethinkcode.robots.infrastructure.config;

import com.google.gson.JsonObject;

/**
 * Validates configuration settings.
 */
public class ConfigurationValidator {
    public static void validateConfig(JsonObject config) throws IllegalArgumentException {
        if (!config.has("hibernate.connection.url")) {
            throw new IllegalArgumentException("Missing hibernate.connection.url in configuration");
        }
        if (!config.get("hibernate.connection.url").getAsString().startsWith("jdbc:sqlite:")) {
            throw new IllegalArgumentException("Invalid SQLite URL in configuration");
        }
    }
}