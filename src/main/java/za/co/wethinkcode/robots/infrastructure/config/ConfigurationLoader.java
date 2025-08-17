package za.co.wethinkcode.robots.infrastructure.config;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.FileReader;
import java.io.IOException;

/**
 * Loads configuration from a JSON file.
 */
public class ConfigurationLoader {
    public static JsonObject loadConfiguration(String configFile) throws IOException {
        try (FileReader reader = new FileReader(configFile)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }
}