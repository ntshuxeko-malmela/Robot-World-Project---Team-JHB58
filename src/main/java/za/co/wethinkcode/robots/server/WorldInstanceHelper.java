package za.co.wethinkcode.robots.server;

import za.co.wethinkcode.robots.world.World;

public class WorldInstanceHelper {
    
    public static World createInstance(String[] args) {
        return args.length > 0 ? new World(false) : new World(true);
    }
}
