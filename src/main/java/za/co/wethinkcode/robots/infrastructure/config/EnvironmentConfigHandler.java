package za.co.wethinkcode.robots.infrastructure.config;

import java.io.IOException;
import java.util.Properties;

/**
 * EnvironmentConfigHandler manages environment-specific configuration loading.
 * It loads default and environment-specific properties, merging them with environment precedence.
 */
public class EnvironmentConfigHandler {
    private final ConfigurationLoader loader;

    public EnvironmentConfigHandler(ConfigurationLoader loader) {
        this.loader = loader;
    }

    /**
     * Loads configuration properties for the specified environment.
     * If env is null or empty, loads only the default configuration.
     * Otherwise, loads default config and overrides with environment-specific config.
     *
     * @param env The environment name (e.g., "dev", "prod"), or null for default.
     * @return A Properties object with merged configuration.
     * @throws IOException If any configuration file cannot be read.
     */
    public Properties loadEnvironmentConfig(String env) throws IOException {
        Properties defaultProps = loader.loadProperties(null); // Load default config
        if (env == null || env.trim().isEmpty()) {
            return defaultProps;
        }

        // Load environment-specific config (e.g., config-dev.properties)
        String envConfigPath = "src/main/resources/config-" + env + ".properties";
        Properties envProps = loader.loadProperties(envConfigPath);

        // Merge: environment properties override defaults
        Properties mergedProps = new Properties();
        mergedProps.putAll(defaultProps);
        mergedProps.putAll(envProps);
        return mergedProps;
    }
}