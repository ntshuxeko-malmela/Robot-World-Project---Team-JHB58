package za.co.wethinkcode.robots.infrastructure.config;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Utility class for loading JSON configuration files from either the classpath or filesystem.
 * <p>
 * This class provides static methods to load configuration data in JSON format,
 * primarily looking in the classpath first before falling back to filesystem.
 * </p>
 */
public class ConfigurationLoader {
    /**
     * Loads a JSON configuration file from the classpath or filesystem.
     *
     * @param configFile The path to the configuration file to load
     * @return JsonObject containing the parsed configuration data
     * @throws IOException If the file cannot be found or read
     *
     * @implNote Currently only supports loading from classpath
     * @implNote Filesystem loading is commented out but available as fallback
     */
    public static JsonObject loadConfiguration(String configFile) throws IOException {
        // Try to load from classpath first
        ClassLoader classLoader = ConfigurationLoader.class.getClassLoader();
        try {
            var stream = classLoader.getResourceAsStream(configFile);
            if (stream != null) {
                try (InputStreamReader reader = new InputStreamReader(stream)) {
                    return JsonParser.parseReader(reader).getAsJsonObject();
                }
            } else {
                throw new IOException(configFile + " not found on classpath");
            }
        } catch (Exception e) {
            throw new IOException("Failed to load " + configFile + " from classpath", e);
        }
        // Fallback to file system (should not reach here)
        // try (FileReader fileReader = new FileReader(configFile)) {
        //     return JsonParser.parseReader(fileReader).getAsJsonObject();
        // }
    }
}