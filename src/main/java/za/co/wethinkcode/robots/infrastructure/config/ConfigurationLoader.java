package za.co.wethinkcode.robots.infrastructure.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * ConfigurationLoader is responsible for loading configuration properties from a file.
 */
public class ConfigurationLoader {
    private static final String DEFAULT_CONFIG_PATH = "src/main/resources/config.properties";

    /**
     * Loads properties from the specified configuration file path.
     * If the file path is null or empty, uses the default path.
     *
     * @param configFilePath The path to the configuration file, or null for default.
     * @return A Properties object containing the loaded configuration.
     * @throws IOException If the file cannot be read or found.
     */
    public Properties loadProperties(String configFilePath) throws IOException {
        String path = (configFilePath == null || configFilePath.trim().isEmpty())
                ? DEFAULT_CONFIG_PATH
                : configFilePath;
        File file = new File(path);
        Properties properties = new Properties();
        try (FileInputStream fileInputStream = new FileInputStream(file)) {
            properties.load(fileInputStream);
        }
        return properties;
    }
}