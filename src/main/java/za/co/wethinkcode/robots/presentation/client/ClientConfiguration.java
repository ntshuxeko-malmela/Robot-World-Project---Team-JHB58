package za.co.wethinkcode.robots.presentation.client;

import za.co.wethinkcode.robots.infrastructure.config.Config;

public class ClientConfiguration {

    /**
     * Loads configuration for the client.
     * @param configFile The path to the configuration file.
     */
    public static void loadConfiguration(String configFile) {
        Config.loadConfig(configFile);
    }

    /**
     * Gets the server host.
     * @return The host address.
     */
    public static String getHost() {
        return Config.HOST;
    }

    /**
     * Gets the server port.
     * @return The port number.
     */
    public static int getPort() {
        return Config.PORT;
    }
}