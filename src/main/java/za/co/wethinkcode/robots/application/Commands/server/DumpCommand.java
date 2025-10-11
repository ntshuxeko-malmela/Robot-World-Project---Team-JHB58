package za.co.wethinkcode.robots.application.Commands.server;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.application.Commands.Command;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.world.AsciiWorld;
import za.co.wethinkcode.robots.domain.world.World;

import java.util.List;

/**
 * The Dump class represents a command to dump the current state of the world.
 * It extends the Command class and implements the execute method to perform the dump action.

 */
public class DumpCommand extends Command {
    // Singleton instance
    private static DumpCommand instance;

    /**
     * Private constructor for DumpCommand.
     * Sets the command name to "dump".
     */
    private DumpCommand() {
        super("dump");
    }

    /**
     * Gets the singleton instance of DumpCommand.
     *
     * @return The singleton instance of DumpCommand
     */
    public static synchronized DumpCommand getInstance() {
        if (instance == null) {
            instance = new DumpCommand();
        }
        return instance;
    }


    /**
     * Prints the current state of the obstacles in the world.
     *
     * @param obstacleList the list of obstacles to be printed
     */
    public void listObstacles(List<Obstacle> obstacleList) {
        for (int i = 0; i < obstacleList.size(); i++) {
            System.out.println("Obstacle " + (i + 1) + ": " + obstacleList.get(i));
        }
    }


    @Override
    public JsonObject execute(World world) {
        dump(world);
        return new JsonObject();
    }

    /**
     * Prints the current state of the world, including the robots and obstacles.
     *
     * @param world the world to be dumped
     */
    public void dump(World world) {
        System.out.println("Dumping world...");
        int width = world.getWorldwidth();
        int height = world.getWorldheight();
        System.out.println("the size of the world is :" + width + "," + height);

        // Print robots
        List<za.co.wethinkcode.robots.domain.robot.Robot> robots = world.getRobots();
        if (robots == null || robots.isEmpty()) {
            System.out.println("There are currently no Robots in the world.");
        } else {
            System.out.println("Robots currently in the World");
            for (za.co.wethinkcode.robots.domain.robot.Robot robot : robots) {
                System.out.println("Name: " + robot.getName() + ", Position: " + robot.getPosition());
            }
        }

        // Print obstacles
        List<Obstacle> obstacles = world.getObstacleList();
        System.out.println("Obstacles currently in world:");
        if (obstacles != null && !obstacles.isEmpty()) {
            for (int i = 0; i < obstacles.size(); i++) {
                Obstacle o = obstacles.get(i);
                System.out.println("Obstacle " + (i + 1) + ": " + o.toString());
            }
        }

        // Write ASCII world to file
        try {
            AsciiWorld asciiWorld = new AsciiWorld(world);
            asciiWorld.writeToFile("Ascii-World.txt");
            System.out.println("Successfully wrote world to Ascii-World.txt");
        } catch (Exception e) {
            System.out.println("Failed to write ASCII world: " + e.getMessage());
        }

        // Print legend
        System.out.println("------Legend-------");
        System.out.println("MOUNTAIN :      '^'");
        System.out.println("LAKE :          '~'");
        System.out.println("BOTTOMLESS_PIT :'■'");
    }

}
