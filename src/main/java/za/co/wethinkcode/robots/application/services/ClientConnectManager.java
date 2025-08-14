package za.co.wethinkcode.robots.application.services;

import java.util.concurrent.ConcurrentHashMap;

public class ClientConnectManager {
    private static final ConcurrentHashMap<String,Server> serverMap = new ConcurrentHashMap<>();

    public static void registerRobotWithServer(String robotName, Server server){
        serverMap.put(robotName, server);
    }

    public static void unregisterRobot(String robotName){
        serverMap.remove(robotName);
    }

    public static boolean isRobotConnected(String robotName){
        return serverMap.containsKey(robotName);
    }
}
