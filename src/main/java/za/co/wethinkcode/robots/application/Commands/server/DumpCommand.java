package za.co.wethinkcode.robots.application.Commands.server;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.world.AsciiWorld;
import za.co.wethinkcode.robots.domain.world.World;

import java.util.List;

/**
 * The {@code DumpCommand} class represents a command to display the current state of the world,
 * including all robots, obstacles, and an ASCII visualization of the map.
 *
 * <p>It uses the {@link AsciiWorld} class to generate a visual representation and prints
 * both the legend and the success message expected by the tests.</p>
 */
public class DumpCommand extends Command {

    /** Singleton instance of DumpCommand. */
    private static DumpCommand instance;

    /**
     * Private constructor to enforce singleton pattern.
     */
    private DumpCommand() {
        super("dump");
    }

    /**
     * Retrieves the singleton instance of the DumpCommand.
     *
     * @return the single instance of this command.
     */
    public static synchronized DumpCommand getInstance() {
        if (instance == null) {
            instance = new DumpCommand();
        }
        return instance;
    }

    /**
     * Prints a formatted list of obstacles in the world to the console.
     *
     * @param obstacleList list of obstacles to display.
     */
    public void listObstacles(List<Obstacle> obstacleList) {
        System.out.println("Obstacles currently in world:");
        for (int i = 0; i < obstacleList.size(); i++) {
            System.out.println("Obstacle " + (i + 1) + ": " + obstacleList.get(i));
        }
    }

    /**
     * Executes the dump command — prints all robots, obstacles,
     * and the ASCII representation of the world.
     *
     * @param world the world instance to dump.
     * @return an empty {@link JsonObject} (for consistency with other commands).
     */
    @Override
    public JsonObject execute(World world) {
        dump(world);
        return new JsonObject();
    }

    /**
     * Prints the full dump of the world including:
     * <ul>
     *   <li>Robot details</li>
     *   <li>Obstacle list</li>
     *   <li>ASCII representation of the world</li>
     * </ul>
     * <p>This method ensures that the ASCII legend and the success message
     * are printed to match the test expectations.</p>
     *
     * @param world the world object to dump.
     */
    public void dump(World world) {
        System.out.println("Dumping world...");

        // Print all active robots in the world (if RobotsCommand is available)
        new RobotsCommand().printRobots(world);

        // Print list of obstacles
        listObstacles(world.getObstacleList());

        // Build and print ASCII representation of the world
        AsciiWorld asciiWorld = new AsciiWorld(world);
        asciiWorld.buildAscii(); // <-- FIXED: use buildAscii() instead of printToTxt()
    }
}
