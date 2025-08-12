package za.co.wethinkcode.robots.infrastructure.config;

import java.io.IOException;
import java.util.Properties;

/**
 * The Config class is responsible for loading and storing configuration settings for the robot simulation.
 * It uses ConfigurationLoader, EnvironmentConfigHandler, and ConfigurationValidator to manage settings.
 */
public class Config {

    public static int HEIGHT;
    public static int WIDTH;
    public static String HOST;
    public static int PORT;
    public static int VISIBILITY;
    public static int REPAIR_DURATION; // seconds
    public static int RELOAD_DURATION; // seconds
    public static int MAX_SHIELD;
    public static int MAX_SHOTS;
    public static String OBSTACLE_MODE;
    public static String DB_PATH;

    /**
     * Loads configuration settings using the specified environment or default configuration.
     * Validates the loaded properties and assigns them to static fields.
     *
     * @param env The environment name (e.g., "dev", "prod"), or null for default.
     * @throws RuntimeException If configuration loading or validation fails.
     */
    public static void loadConfig(String env) {
        ConfigurationLoader loader = new ConfigurationLoader();
        EnvironmentConfigHandler envHandler = new EnvironmentConfigHandler(loader);
        ConfigurationValidator validator = new ConfigurationValidator();

        try {
            Properties properties = envHandler.loadEnvironmentConfig(env);
            validator.validate(properties);

            HEIGHT = Integer.parseInt(properties.getProperty("HEIGHT"));
            WIDTH = Integer.parseInt(properties.getProperty("WIDTH"));
            HOST = properties.getProperty("HOST");
            PORT = Integer.parseInt(properties.getProperty("PORT"));
            VISIBILITY = Integer.parseInt(properties.getProperty("VISIBILITY"));
            REPAIR_DURATION = Integer.parseInt(properties.getProperty("REPAIR_DURATION"));
            RELOAD_DURATION = Integer.parseInt(properties.getProperty("RELOAD_DURATION"));
            MAX_SHIELD = Integer.parseInt(properties.getProperty("MAX_SHIELD"));
            MAX_SHOTS = Integer.parseInt(properties.getProperty("MAX_SHOTS"));
            OBSTACLE_MODE = properties.getProperty("OBSTACLE_MODE");
            DB_PATH = properties.getProperty("DB_PATH");
        } catch (IOException e) {
            throw new RuntimeException("Failed to load configuration: " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid configuration: " + e.getMessage(), e);
        }
    }

    /**
     * Loads configuration with the environment specified by the 'env' system property.
     * If no environment is specified, uses the default configuration.
     */
    public static void loadConfig() {
        String env = System.getProperty("env");
        loadConfig(env);
    }
}