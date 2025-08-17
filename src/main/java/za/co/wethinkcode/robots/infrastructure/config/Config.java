package za.co.wethinkcode.robots.infrastructure.config;

import com.google.gson.JsonObject;
import java.io.FileReader;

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
    public static void loadConfig(String configFile) {
        try {
            JsonObject config = ConfigurationLoader.loadConfiguration(configFile);
            HEIGHT = config.get("HEIGHT").getAsInt();
            WIDTH = config.get("WIDTH").getAsInt();
            HOST = config.get("HOST").getAsString();
            PORT = config.get("PORT").getAsInt();
            VISIBILITY = config.get("VISIBILITY").getAsInt();
            REPAIR_DURATION = config.get("REPAIR_DURATION").getAsInt();
            RELOAD_DURATION = config.get("RELOAD_DURATION").getAsInt();
            MAX_SHIELD = config.get("MAX_SHIELD").getAsInt();
            MAX_SHOTS = config.get("MAX_SHOTS").getAsInt();
            OBSTACLE_MODE = config.get("OBSTACLE_MODE").getAsString();
            DB_PATH = config.get("DB_PATH").getAsString();
        } catch (Exception e) {
            throw new RuntimeException("Failed to load configuration: " + e.getMessage(), e);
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