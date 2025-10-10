//package za.co.wethinkcode.robots.infrastructure.server;
//
//import za.co.wethinkcode.robots.infrastructure.config.Config;
//import za.co.wethinkcode.robots.presentation.server.console.MultiServers;
//
//public class ConfigOverrideHelper {
//
//    public static void OverRideConfigProperties(MultiServers command) {
//        Config.PORT = command.getPort();
//
//        if (command.getHeight() > 0 && command.getWidth() > 0) {
//            Config.HEIGHT = command.getHeight();
//            Config.WIDTH = command.getWidth();
//            Config.OBSTACLE_MODE = "none";
//        }
//
//        if (!command.getObstacle().equalsIgnoreCase("none")) {
//            Config.OBSTACLE_MODE = "none";
//        }
//    }
//}