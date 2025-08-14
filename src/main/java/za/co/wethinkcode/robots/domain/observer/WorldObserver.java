package za.co.wethinkcode.robots.domain.observer;
import za.co.wethinkcode.robots.domain.world.World;

public interface WorldObserver {
    /**
     * Called when the world state has been updated
     * @param world
     */
    void onWorldUpdated(World world);
}
