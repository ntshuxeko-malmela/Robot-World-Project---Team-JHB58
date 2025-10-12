package za.co.wethinkcode.robots.domain.world;

import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.robot.Robot;

import java.io.FileWriter;
import java.io.IOException;

/**
 * The {@code AsciiWorld} class is responsible for generating an ASCII representation of the world.
 * It visualizes obstacles and robots within a 2D grid, prints the output to the console,
 * and writes it to a file named {@code Ascii-World.txt}.
 *
 * <p>This class helps visualize the current world state for debugging, logging,
 * or textual display in tests.</p>
 */
public class AsciiWorld {
    /** Holds the generated ASCII art content for the world. */
    private final StringBuilder content = new StringBuilder();

    /** The world instance used to generate ASCII representation. */
    private final World world;

    /** The calculated width of the ASCII grid. */
    private final int width;

    /** The calculated height of the ASCII grid. */
    private final int height;

    /**
     * Constructs a new {@code AsciiWorld} representation for the given world.
     *
     * @param world the {@link World} object representing the current world state.
     */
    public AsciiWorld(World world) {
        this.world = world;
        // The BOTTOM_RIGHT coordinate defines the maximum X and Y boundaries of the world.
        this.width = world.getBOTTOM_RIGHT().getX() + 1;
        this.height = world.getBOTTOM_RIGHT().getY() + 1;

        // Add a legend to explain what each symbol represents.
        content.append("\n------Legend-------\n")
                .append("MOUNTAIN :      '^'\n")
                .append("LAKE :          '~'\n")
                .append("BOTTOMLESS_PIT :'■'\n");
    }

    /**
     * Returns the current ASCII content as a StringBuilder.
     *
     * @return the current ASCII content.
     */
    public StringBuilder getContent() {
        return content;
    }

    /**
     * Generates the ASCII representation of the world grid.
     * This method creates a 2D grid, fills in obstacles and robots, and returns the result.
     *
     * @return a 2D String array representing the ASCII grid.
     */
    public String[][] printToTxt() {
        String[][] grid = initializeGrid();
        fillObstaclesInGrid(grid);
        fillRobotsInGrid(grid);
        return grid;
    }

    /**
     * Initializes the ASCII grid with blank spaces.
     *
     * @return a 2D grid filled with spaces.
     */
    private String[][] initializeGrid() {
        String[][] grid = new String[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                grid[y][x] = " ";
            }
        }
        return grid;
    }

    /**
     * Fills all obstacles from the world into the ASCII grid.
     *
     * @param grid the ASCII grid to modify.
     */
    private void fillObstaclesInGrid(String[][] grid) {
        for (Obstacle obstacle : world.getObstacles()) {
            Position topLeft = obstacle.getTopLeft();
            Position bottomRight = obstacle.getBottomRight();

            // Determine the correct character symbol for the obstacle type.
            String chr = switch (obstacle.getType()) {
                case MOUNTAIN -> "^";
                case LAKE -> "~";
                case BOTTOMLESS_PIT -> "■";
            };

            fillObstacleAreaInGrid(grid, topLeft, bottomRight, chr);
        }
    }

    /**
     * Draws a rectangular area for the given obstacle symbol within the grid.
     *
     * @param grid the ASCII grid.
     * @param topLeft the top-left position of the obstacle.
     * @param bottomRight the bottom-right position of the obstacle.
     * @param chr the character used to represent the obstacle.
     */
    private void fillObstacleAreaInGrid(String[][] grid, Position topLeft, Position bottomRight, String chr) {
        for (int y = topLeft.getY(); y <= bottomRight.getY(); y++) {
            for (int x = topLeft.getX(); x <= bottomRight.getX(); x++) {
                if (isInsideGrid(x, y, width, height)) {
                    grid[y][x] = chr;
                }
            }
        }
    }

    /**
     * Fills all robots from the world into the ASCII grid.
     * Each robot is represented by the first letter of its name in uppercase.
     *
     * @param grid the ASCII grid to modify.
     */
    private void fillRobotsInGrid(String[][] grid) {
        for (Robot robot : world.getBots()) {
            Position pos = robot.getPosition();
            if (isInsideGrid(pos.getX(), pos.getY(), width, height)) {
                char firstLetter = Character.toUpperCase(robot.getName().charAt(0));
                grid[pos.getY()][pos.getX()] = String.valueOf(firstLetter);
            }
        }
    }

    /**
     * Builds the ASCII world representation, prints it to the console,
     * and writes it to the "Ascii-World.txt" file.
     */
    public void buildAscii() {
        String[][] grid = printToTxt();

        // Build the top border
        content.append(" ");
        content.append("_".repeat(width));
        content.append("\n");

        // Build the grid contents (printed top-to-bottom visually)
        for (int y = height - 1; y >= 0; y--) {
            content.append("|");
            for (int x = 0; x < width; x++) {
                content.append(grid[y][x]);
            }
            content.append("|\n");
        }

        // Build the bottom border
        content.append(" ");
        content.append("-".repeat(width));
        content.append("\n");

        // ✅ Print ASCII world content to console so tests can capture it
        System.out.println(content.toString());

        // Write to file and log success
        try (FileWriter writer = new FileWriter("Ascii-World.txt")) {
            writer.write(content.toString());
            System.out.println("\nSuccessfully wrote world to Ascii-World.txt");
        } catch (IOException e) {
            System.out.println("\nFailed to write to file: " + e.getMessage());
        }
    }

    /**
     * Writes the ASCII world grid to a custom file (used for debugging or exports).
     *
     * @param filename the name of the file to write to.
     * @throws IOException if writing to the file fails.
     */
    public void writeToFile(String filename) throws IOException {
        String[][] grid = printToTxt();
        try (FileWriter writer = new FileWriter(filename)) {
            for (String[] row : grid) {
                for (String cell : row) {
                    writer.write(cell);
                }
                writer.write(System.lineSeparator());
            }
        }
    }

    /**
     * Checks if a given coordinate is within the grid boundaries.
     *
     * @param x the x-coordinate.
     * @param y the y-coordinate.
     * @param width the grid width.
     * @param height the grid height.
     * @return {@code true} if inside grid bounds, otherwise {@code false}.
     */
    private boolean isInsideGrid(int x, int y, int width, int height) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }
}
