package za.co.wethinkcode.robots.infrastructure.config;

import com.google.gson.JsonObject;

/**
 * Provides validation for application configuration settings.
 * <p>
 * This utility class validates that required configuration values are present
 * and properly formatted before being used by the application.
 * </p>
 */
public class ConfigurationValidator {
    /**
     * Validates the structure and content of a configuration JSON object.
     *
     * @param config The JsonObject containing configuration settings to validate
     * @throws IllegalArgumentException If the configuration is missing required fields
     *                                 or contains invalid values
     *
     * @implSpec Validates that:
     * <ul>
     *   <li>The configuration contains a 'hibernate.connection.url' field</li>
     *   <li>The database URL is properly formatted for SQLite</li>
     * </ul>
     */
    public static void validateConfig(JsonObject config) throws IllegalArgumentException {
        if (!config.has("hibernate.connection.url")) {
            throw new IllegalArgumentException("Missing hibernate.connection.url in configuration");
        }
        if (!config.get("hibernate.connection.url").getAsString().startsWith("jdbc:sqlite:")) {
            throw new IllegalArgumentException("Invalid SQLite URL in configuration");
        }
    }
}