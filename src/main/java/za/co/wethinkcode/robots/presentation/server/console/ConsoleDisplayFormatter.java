package za.co.wethinkcode.robots.presentation.server.console;

import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;
import java.util.List;

public class ConsoleDisplayFormatter {
    public static String formatDump(World world) {
        StringBuilder output = new StringBuilder("World Dump:\n");
        output.append("  Size: ").append(world.getWorldwidth()).append("x").append(world.getWorldheight()).append("\n");
        output.append("  Obstacles: ").append(world.getObstacles().size()).append("\n");
        world.getObstacles().forEach(obstacle ->
                output.append("    - ").append(obstacle.getType()).append(" at ").append(obstacle.getPosition()).append("\n"));
        output.append("  Robots: ").append(world.getRobots().size()).append("\n");
        world.getRobots().forEach(robot ->
                output.append("    - ").append(robot.getName()).append(": ").append(robot.getState()).append("\n"));
        return output.toString();
    }

    public static String formatRobots(List<Robot> robots) {
        StringBuilder output = new StringBuilder("Robots in World:\n");
        if (robots.isEmpty()) {
            output.append("  No robots present.\n");
        } else {
            robots.forEach(robot ->
                    output.append("  - ").append(robot.getName()).append(": ").append(robot.getState()).append("\n"));
        }
        return output.toString();
    }
}