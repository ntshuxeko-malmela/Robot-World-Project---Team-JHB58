package za.co.wethinkcode.robots.infrastructure.config;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Utility class for loading JSON configuration files from either the classpath or filesystem.
 * <p>
 * Provides static methods to load configuration data in JSON format.
 * </p>
 */
public class ConfigurationLoader {

    /**
     * Loads a JSON configuration file from the classpath or filesystem using a String path.
     *
     * @param configFile The path to the configuration file
     * @return JsonObject containing parsed configuration
     * @throws IOException If file cannot be found or read
     */
    public static JsonObject loadConfiguration(String configFile) throws IOException {
        ClassLoader classLoader = ConfigurationLoader.class.getClassLoader();
        var stream = classLoader.getResourceAsStream(configFile);
        if (stream != null) {
            try (InputStreamReader reader = new InputStreamReader(stream)) {
                return JsonParser.parseReader(reader).getAsJsonObject();
            }
        } else {
            throw new IOException(configFile + " not found on classpath");
        }
    }

    /**
     * Loads a JSON configuration from an InputStreamReader.
     *
     * @param reader InputStreamReader of the configuration file
     * @return JsonObject containing parsed configuration
     * @throws IOException If reading fails
     */
    public static JsonObject loadConfiguration(InputStreamReader reader) throws IOException {
        try {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (Exception e) {
            throw new IOException("Failed to parse configuration from InputStreamReader", e);
        }
    }
}
