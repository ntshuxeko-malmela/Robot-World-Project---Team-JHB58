package za.co.wethinkcode.robots.server;

import za.co.wethinkcode.robots.config.Config;

public class PortConfigurationHelper {
    
    public static int determinePort(String[] args) {
        int port = Config.PORT;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid port argument, using default from config: " + Config.PORT);
            }
        }
        return port;
    }
}
