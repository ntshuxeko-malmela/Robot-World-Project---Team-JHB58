package za.co.wethinkcode.robots.world;

import za.co.wethinkcode.robots.Position;
import za.co.wethinkcode.robots.obstacle.Obstacle;
import za.co.wethinkcode.robots.robot.Robot;
import java.io.FileWriter;
import java.io.IOException;
import static za.co.wethinkcode.robots.config.Config.*;

/**
 * The AsciiWorld class is responsible for generating an ASCII representation of the world.
 * It takes a World object and creates a text file with the current state of the world,
 * including obstacles and robots.
 */
public class AsciiWorld {
    private StringBuilder content = new StringBuilder();
    private World world ;
    int width = WIDTH;  // Use WIDTH from Config
    int height = HEIGHT;
    String[][] grid = new String[height][width];


    /**
     * Constructor for AsciiWorld.
     * @param world The World object representing the current state of the world.
     */
    public AsciiWorld(World world) {
        this.world =world;
        content.append("\n------Legend-------\n" +
                       "MOUNTAIN :      '^'\n" +
                       "LAKE :          '~'\n" +
                       "BOTTOMLESS_PIT :'■'\n");
    }

    /**
     * Returns the content of the ASCII representation.
     * @return A StringBuilder containing the ASCII representation of the world.
     */
    public StringBuilder getContent() {
        return content;
    }
    /**
     * Generates an ASCII representation of the world and writes it to a text file.
     */
    public String creatingObsacleAscii() {
        String chr = null;
        for (Obstacle obstacle : world.getObstacles()) {
//            Position topLeft = obstacle.getTopLeft();
//            Position bottomRight = obstacle.getBottomRight();
            chr = switch (obstacle.getType()) {
                case MOUNTAIN -> "^";
                case LAKE -> "~";
                case BOTTOMLESS_PIT -> "■";
            };
        }
        return chr;
    }
    public String[][] printToTxt() {

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                grid[y][x] = " ";
            }
        }

//        Obstacle obstacle= (Obstacle) world.getObstacles();
//        Position bottomRight = obstacle.getBottomRight();
//        Position topLeft = obstacle.getBottomRight();
        for (Obstacle obstacle : world.getObstacles()) {
            Position topLeft = obstacle.getTopLeft();
            Position bottomRight = obstacle.getBottomRight();
            String chr = switch (obstacle.getType()) {
                case MOUNTAIN -> "^";
                case LAKE -> "~";
                case BOTTOMLESS_PIT -> "■";
            };
            for (int y = topLeft.getY(); y <= bottomRight.getY(); y++) {
                for (int x = topLeft.getX(); x <= bottomRight.getX(); x++) {
                    if (isInsideGrid(x, y, width, height)) {
                        grid[y][x] = chr;
                    }
                }
            }
        }


        for (Robot robot : world.getBots()) {
            Position pos = robot.getPosition();
            grid[pos.getY()][pos.getX()] = robot.getName().substring(0,1).toUpperCase();
        }
        return grid;
    }

    public void creatingBoundaries(){
        content.append(" ");
        content.append("_".repeat(width));
        content.append("\n");
    }

    public void buildAscii(){
        creatingBoundaries();
        for (int y = 0; y < height; y++) {
            content.append("|");
            for (int x = 0; x < width; x++) {
                content.append(printToTxt()[y][x]);
            }
            content.append("|\n");
        }
        creatingBoundaries();

        try (FileWriter writer = new FileWriter("Ascii-World.txt")) {
            writer.write(content.toString());
            System.out.println("\nSuccessfully wrote world to Ascii-World.txt");
        } catch (IOException e) {
            System.out.println("\nFailed to write to file: " + e.getMessage());
        }
    }

    /**
     * Checks if the given coordinates are inside the grid boundaries.
     * @param x The x-coordinate.
     * @param y The y-coordinate.
     * @param width The width of the grid.
     * @param height The height of the grid.
     * @return true if the coordinates are inside the grid, false otherwise.
     */
    private boolean isInsideGrid(int x, int y, int width, int height) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }
}
