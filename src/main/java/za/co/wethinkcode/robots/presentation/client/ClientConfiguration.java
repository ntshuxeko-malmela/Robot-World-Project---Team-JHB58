package za.co.wethinkcode.robots.presentation.client;

import za.co.wethinkcode.robots.infrastructure.config.Config;

public class ClientConfiguration {
    private static ClientConfiguration instance;
    private String host = "localhost";
    private int port = 5000;
    private int height = 200;
    private int width = 200;
    private int connectionTimeout = 5000; // 5 seconds
    private int readTimeout = 10000; // 10 seconds

    private ClientConfiguration() {}

    public static synchronized ClientConfiguration getInstance() {
        if (instance == null) {
            instance = new ClientConfiguration();
        }
        return instance;
    }

    public void loadConfig(String configFile) {
        Config.loadConfig(configFile);
        this.host = Config.HOST;
        this.port = Config.PORT;
        this.height = Config.HEIGHT;
        this.width = Config.WIDTH;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public int getHeight() {
        return height;
    }

    public int getWidth() {
        return width;
    }

    public int getConnectionTimeout() {
        return connectionTimeout;
    }

    public int getReadTimeout() {
        return readTimeout;
    }
}