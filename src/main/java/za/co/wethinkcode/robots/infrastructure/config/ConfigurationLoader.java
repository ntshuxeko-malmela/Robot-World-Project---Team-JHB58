package za.co.wethinkcode.robots.infrastructure.config;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Loads configuration from a JSON file.
 */
public class ConfigurationLoader {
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