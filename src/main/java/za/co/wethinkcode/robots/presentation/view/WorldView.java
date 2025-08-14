package za.co.wethinkcode.robots.presentation.view;

import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.presentation.model.WorldDisplayModel;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class WorldView {
    private final JFrame frame;
    private  JPanel[][] gridCells;
    private  JLabel[][] cellLabels;
    private final JLabel robotList ;
    private final Map<String, Position> botPreviousPos;
    private final Map<String, ImageIcon> robotSprites;
    private final WorldImageLoader imageLoader;
    private int currentAvaterIndex = 0;

    public WorldView(){
        this.frame = new JFrame("Toy Robot");
        this.robotList = new JLabel();
        this.botPreviousPos = new HashMap<>();
        this.robotSprites = new HashMap<>();
        this.imageLoader = new WorldImageLoader();
    }

    public void initialize(WorldDisplayModel worldModel){
        int height = worldModel.getHeight();
        int width = worldModel.getWidth();

        this.gridCells = new JPanel[height][width];
        this.cellLabels = new JLabel[height][width];

        setupFrame(worldModel);
        render(worldModel);
    }

    private void setupFrame(WorldDisplayModel worldModel){
        int height = worldModel.getHeight();
        int width = worldModel.getWidth();

        JPanel statusPanel = createStatusPanel(worldModel);
        JPanel worldGridPanel = createWorldGrid(height,width);
        JPanel controlPanel = createControlPanel();

        frame.setLayout(new BorderLayout());
        frame.add(statusPanel, BorderLayout.NORTH);
        frame.add(worldGridPanel, BorderLayout.CENTER);
        frame.add(controlPanel, BorderLayout.SOUTH);
        frame.setTitle("Toy Robot");
        frame.setSize(400, 560);
        frame.setAlwaysOnTop(true);
        frame.setVisible(true);
    }

    private JPanel createStatusPanel(WorldDisplayModel worldModel){
        JPanel statusPanel = new JPanel(new GridLayout(5,1));
        statusPanel.add(new JLabel("World Size: " + worldModel.getWidth() + "x" + worldModel.getHeight()));
        statusPanel.add(robotList);
        statusPanel.add(new JLabel("- Lake", imageLoader.getWaterIcon(), JLabel.LEFT));
        statusPanel.add(new JLabel("- Mountain", imageLoader.getMountainIcon(), JLabel.LEFT));
        statusPanel.add(new JLabel("- Bottomless Pit", imageLoader.getPitIcon(), JLabel.LEFT));

        return statusPanel;
    }

    private JPanel createWorldGrid(int height, int width){
        JPanel worldGridPanel = new JPanel(new GridLayout(height,width));
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                gridCells[y][x] = new JPanel(new BorderLayout());
                gridCells[y][x].setPreferredSize(new Dimension(20, 20));
                gridCells[y][x].setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
                gridCells[y][x].setBackground(Color.WHITE);

                JLabel label = new JLabel();
                cellLabels[y][x] = label;
                gridCells[y][x].add(label);

                worldGridPanel.add(gridCells[y][x]);
            }
        }
        return worldGridPanel;
    }

    private JPanel createControlPanel(){
        JPanel controlPanel = new JPanel();
        controlPanel.add(new JButton("Quit Server"));
        return controlPanel;
    }

    public void render(WorldDisplayModel worldModel){
        if (cellLabels == null){
            return;
        }

        updateRobotList(worldModel.getRobots());
        assignAvatarsToNewRobots(worldModel.getRobots());
        clearMovedRobots(worldModel.getRobots());
        clearDeadRobots(worldModel.getRobots());
        drawRobots(worldModel.getRobots());
        drawObstacles(worldModel.getObstacles());
    }

    private void updateRobotList(List<Robot> robots){
        StringBuilder robotText = new StringBuilder("Robots: ");
        for (Robot robot : robots){
            robotText.append(robot.getName()).append(" ");
        }
        robotList.setText(robotText.toString());
    }

    private void assignAvatarsToNewRobots(List<Robot> robots){
        for (Robot robot : robots){
            if (!robotSprites.containsKey(robot.getName())){
                ImageIcon[] avatars = imageLoader.getRobotsAvatars();
                robotSprites.put(robot.getName(),avatars[currentAvaterIndex % avatars.length]);
                currentAvaterIndex++;
            }
        }
    }

    private void clearMovedRobots(List<Robot> robots){
        for (Robot robot : robots){
            String name = robot.getName();
            Position newPos = robot.getPosition();
            Position oldPos = botPreviousPos.get(name);

            if (oldPos != null && !oldPos.equals(newPos)){
                cellLabels[oldPos.getY()][oldPos.getX()].setIcon(null);
            }

            botPreviousPos.put(name,newPos);
        }
    }

    private void clearDeadRobots(List<Robot> robots){
        Set<String> aliveRobotNames = robots.stream().map(Robot::getName).collect(Collectors.toSet());
        List<String> deadRobots = botPreviousPos.keySet().stream().filter(name -> !aliveRobotNames.contains(name)).toList();

        for (String deadRobot : deadRobots){
            Position pos = botPreviousPos.get(deadRobot);
            cellLabels[pos.getY()][pos.getX()].setIcon(null);
            robotSprites.remove(deadRobot);
            botPreviousPos.remove(deadRobot);
        }
    }

    private void drawRobots(List<Robot> robots){
        for (Robot robot : robots){
            Position pos = robot.getPosition();
            ImageIcon sprite = robotSprites.get(robot.getName());
            JLabel cellLabel = cellLabels[pos.getY()][pos.getX()];
            cellLabel.setIcon(sprite);
            cellLabel.setToolTipText(robot.getName());
        }
    }

    private void drawObstacles(List<Obstacle> obstacles){
        for (Obstacle obstacle : obstacles){
            Position pos = obstacle.getTopLeft();
            if (isValidPosition(pos)){
                ImageIcon icon = getObstacleIcon(obstacle.getType());
                if (icon != null){
                    cellLabels[pos.getY()][pos.getX()].setIcon(icon);
                }
            }
        }
    }

    private boolean isValidPosition(Position pos){
        return pos != null && pos.getY() < cellLabels.length && pos.getX() < cellLabels[0].length;
    }

    private ImageIcon getObstacleIcon(ObstacleType type){
        return switch (type){
            case LAKE -> imageLoader.getWaterIcon();
            case MOUNTAIN -> imageLoader.getMountainIcon();
            case BOTTOMLESS_PIT -> imageLoader.getPitIcon();
        };
    }
}
