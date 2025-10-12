package za.co.wethinkcode.robots.infrastructure.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * The Config class is responsible for loading and storing configuration settings
 * for the robot simulation application.
 *
 * Configuration is loaded from a properties file located in the classpath
 * (e.g., src/main/resources/config.properties).
 */
public class Config {

    public static int HEIGHT;
    public static int WIDTH;
    public static String HOST;
    public static int PORT;
    public static int VISIBILITY;
    public static int REPAIR_DURATION;
    public static int RELOAD_DURATION;
    public static int MAX_SHIELD;
    public static int MAX_SHOTS;
    public static String OBSTACLE_MODE;
    public static String DB_PATH;

    private static boolean isLoaded = false;

    /**
     * Loads configuration properties from a properties file in the classpath.
     *
     * @param configFile The name of the properties file (e.g., "config.properties")
     * @throws RuntimeException if the file cannot be found or read
     */
    public static synchronized void loadConfig(String configFile) {
        // Prevent reloading multiple times unnecessarily
        if (isLoaded) return;

        Properties props = new Properties();

        try (InputStream in = Config.class.getClassLoader().getResourceAsStream(configFile)) {
            if (in == null) {
                throw new RuntimeException(configFile + " not found in classpath. Ensure it is in src/main/resources/");
            }

            props.load(in);

            HEIGHT = getIntProperty(props, "HEIGHT", 10);
            WIDTH = getIntProperty(props, "WIDTH", 10);
            HOST = props.getProperty("HOST", "localhost");
            PORT = getIntProperty(props, "PORT", 5000);
            VISIBILITY = getIntProperty(props, "VISIBILITY", 5);
            REPAIR_DURATION = getIntProperty(props, "REPAIR_DURATION", 3);
            RELOAD_DURATION = getIntProperty(props, "RELOAD_DURATION", 3);
            MAX_SHIELD = getIntProperty(props, "MAX_SHIELD", 5);
            MAX_SHOTS = getIntProperty(props, "MAX_SHOTS", 5);
            OBSTACLE_MODE = props.getProperty("OBSTACLE_MODE", "Random");
            DB_PATH = props.getProperty("DB_PATH", "robots.db");

            isLoaded = true;

        } catch (IOException e) {
            throw new RuntimeException("Failed to load configuration: " + e.getMessage(), e);
        }
    }

    /**
     * Loads configuration from the default properties file "config.properties".
     */
    public static void loadConfig() {
        loadConfig("config.properties");
    }

    private static int getIntProperty(Properties props, String key, int defaultValue) {
        try {
            return Integer.parseInt(props.getProperty(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
