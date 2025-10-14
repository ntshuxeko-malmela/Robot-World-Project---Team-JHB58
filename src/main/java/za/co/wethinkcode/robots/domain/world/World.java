package za.co.wethinkcode.robots.domain.world;

import jakarta.persistence.*;
import za.co.wethinkcode.robots.domain.model.*;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.presentation.gui.WorldGUI;
import za.co.wethinkcode.robots.infrastructure.config.Config;
import za.co.wethinkcode.robots.domain.maze.Maze;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static za.co.wethinkcode.robots.domain.model.UpdateResponse.*;

/**
 * Represents the game world where robots and obstacles exist.
 * Handles robot management, movement, collisions, and optional GUI updates.
 */
@Entity
@Table(name = "worlds")
public class World {

    /** Primary key for JPA persistence */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** Optional name for the world */
    @Column(name = "name")
    private String name;

    /** List of robots in the world */
    @OneToMany(mappedBy = "world", cascade = CascadeType.ALL, fetch=FetchType.LAZY, orphanRemoval = true)
    private List<Robot> robots = new ArrayList<>();

    /** List of obstacles in the world */
    @OneToMany(mappedBy = "world", cascade = CascadeType.ALL, fetch=FetchType.LAZY, orphanRemoval = true)
    private List<Obstacle> obstacleList = new ArrayList<>();

    /** The maze that generates obstacles */
    @Transient
    private Maze maze;

    /** The robot currently active in the world */
    @Transient
    private Robot currentRobot;

    /** Top-left boundary of the world */
    @Transient
    private Position TOP_LEFT;

    /** Bottom-right boundary of the world */
    @Transient
    private Position BOTTOM_RIGHT;

    /** Optional GUI for the world */
    @Transient
    private WorldGUI gui;

    /** Whether to enable GUI */
    @Transient
    private boolean GUI;

    /**
     * Constructor to create a world.
     * @param GUI Whether the GUI should be enabled
     */
    public World(boolean GUI) {
        if (Config.WIDTH <= 0) Config.WIDTH = 200;
        if (Config.HEIGHT <= 0) Config.HEIGHT = 200;

        this.TOP_LEFT = new Position(0, 0);
        this.BOTTOM_RIGHT = new Position(Config.WIDTH - 1, Config.HEIGHT - 1);

        this.maze = new Maze("");
        this.obstacleList.addAll(maze.getObstacles());

        this.robots = new ArrayList<>();
        this.GUI = GUI;

        if (GUI) this.gui = new WorldGUI(this);
    }

    /** Default constructor required by JPA */
    public World() {
        this.GUI = false;
        this.TOP_LEFT = new Position(0, 0);
        this.BOTTOM_RIGHT = new Position(Config.WIDTH - 1, Config.HEIGHT - 1);
    }

    // --------------------------------- Robot Management ---------------------------------

    public void setCurrentRobotByName(String name) {
        for (Robot r : robots) {
            if (r.getName().equals(name)) {
                currentRobot = r;
                return;
            }
        }
    }

    public void setCurrentRobot(Robot robot) {
        this.currentRobot = robot;
    }

    public void addRobot(Robot robot) {
        robot.setPosition(findRandomOpenPosition());
        robot.setWorld(this);
        robots.add(robot);
        currentRobot = robot;
    }

    public void deleteDeadBots() {
        robots.removeIf(r -> r.getStatus() == OperationalStatus.DEAD);
        if (GUI && gui != null) gui.update();
    }

    // --------------------------------- Movement & Validation ---------------------------------

    public boolean isNewPositionAllowed(Position newPosition) {
        if (newPosition == null) return false;

        for (Robot r : robots) {
            if (r == null) continue;
            if (r.equals(currentRobot)) continue;

            Position rPos = r.getPosition();
            if (rPos != null && rPos.equals(newPosition)) {
                return false;
            }
        }

        for (Obstacle o : obstacleList) {
            if (o == null) continue;

            if ((newPosition.isIn(o.getTopLeft(), o.getBottomRight())
                    || o.blocksPath(currentRobot.getPosition(), newPosition))
                    && o.getType() != ObstacleType.BOTTOMLESS_PIT) {
                return false;
            }
        }

        return true;
    }

    public boolean isLaunchAllowed(Position newPosition) {
        for (Robot robot : robots) {
            if (robot.getName().equals(currentRobot.getName())) continue;
            if (robot.getPosition().equals(newPosition)) return false;
        }
        for (Obstacle obstacle : obstacleList) {
            if (newPosition.isIn(obstacle.getTopLeft(), obstacle.getBottomRight())) return false;
        }
        return true;
    }

    public boolean isMovementObstructed(Position newPos) {
        for (Obstacle o : obstacleList) {
            if (o.getType() == ObstacleType.MOUNTAIN && newPos.isIn(o.getTopLeft(), o.getBottomRight()))
                return true;
        }
        return false;
    }

    public UpdateResponse updatePosition(int nrSteps) {
        if (currentRobot == null) return UpdateResponse.FAILURE_OBSTRUCTED;

        Position oldPos = currentRobot.getPosition();
        Position pos = oldPos.newPos(currentRobot.getCurrentDirection(), nrSteps);

        if (pos.isIn(TOP_LEFT, BOTTOM_RIGHT)) {
            if (isNewPositionAllowed(pos)) {
                currentRobot.setPosition(pos);
                if (GUI && gui != null) gui.update();

                for (Obstacle o : getObstacles()) {
                    if (o.getType() == ObstacleType.BOTTOMLESS_PIT
                            && (o.blocksPosition(pos) || o.blocksPath(oldPos, pos))) {
                        currentRobot.setStatus(OperationalStatus.DEAD);
                        return UpdateResponse.DIED_FELL_IN_PIT;
                    }
                }
                return UpdateResponse.SUCCESS;
            } else {
                if (GUI && gui != null) gui.update();
                return UpdateResponse.FAILURE_OBSTRUCTED;
            }
        } else {
            currentRobot.setStatus(OperationalStatus.DEAD);
            if (GUI && gui != null) gui.update();
            return UpdateResponse.FAILURE_OUT_OF_BOUNDS;
        }
    }

    // --------------------------------- Helper Methods ---------------------------------

    private Position findRandomOpenPosition() {
        Random rand = new Random();
        Position pos;
        int attempts = 0;
        do {
            if (++attempts > 100) throw new IllegalStateException("No open positions available.");
            int x = rand.nextInt(Config.WIDTH);
            int y = rand.nextInt(Config.HEIGHT);
            pos = new Position(x, y);
        } while (!isNewPositionAllowed(pos));
        return pos;
    }

    // --------------------------------- Getters & Setters ---------------------------------

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Robot getCurrentRobot() { return currentRobot; }

    public List<Robot> getBots() { return robots; }
    public List<Robot> getRobots() { return robots; }

    public List<Obstacle> getObstacles() { return obstacleList; }

    public Position getTOP_LEFT() { return TOP_LEFT; }
    public Position getBOTTOM_RIGHT() { return BOTTOM_RIGHT; }

    public void setRobots(List<Robot> robots) { this.robots = robots; }

    public List<Obstacle> getObstacleList() { return obstacleList; }
    public void setObstacleList(List<Obstacle> obstacleList) { this.obstacleList = obstacleList; }

    public Maze getMaze() { return maze; }
    public void setMaze(Maze maze) { this.maze = maze; }

    public WorldGUI getGui() { return gui; }
    public void setGui(WorldGUI gui) { this.gui = gui; }

    public boolean isGUI() { return GUI; }
}
