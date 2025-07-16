package za.co.wethinkcode.robots.server;

import za.co.wethinkcode.robots.config.Config;

public class ConfigOverrideHelper {

    public void OverRideConfigProperties(MultiServers command) {
        Config.PORT = command.getPort();
        if (command.getSize() != 0) {
            Config.HEIGHT = command.getSize();
            Config.WIDTH = command.getSize();
        }
    }
}
