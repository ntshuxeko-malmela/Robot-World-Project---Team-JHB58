package za.co.wethinkcode.robots.domain.world;

import jakarta.persistence.*;
import za.co.wethinkcode.robots.domain.maze.Maze;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.robot.Robot;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "worlds")
public class World {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Column(name = "height")
    private int worldheight;

    @Column(name = "width")
    private int worldwidth;

    @OneToMany(mappedBy = "world", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Robot> robots = new ArrayList<>();

    @OneToMany(mappedBy = "world", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Obstacle> obstacles = new ArrayList<>();

    @Transient
    private Maze maze;

    @Transient
    private boolean enableGUI;

    public World() {}

    public World(boolean enableGUI, String mazeConfig) {
        this.enableGUI = enableGUI;
        this.maze = new Maze(mazeConfig);
        this.obstacles = maze.getObstacles();
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getWorldheight() { return worldheight; }
    public void setWorldheight(int worldheight) { this.worldheight = worldheight; }
    public int getWorldwidth() { return worldwidth; }
    public void setWorldwidth(int worldwidth) { this.worldwidth = worldwidth; }
    public List<Robot> getRobots() { return robots; }
    public void setRobots(List<Robot> robots) { this.robots = robots; }
    public List<Obstacle> getObstacles() { return obstacles; }
    public void setObstacles(List<Obstacle> obstacles) { this.obstacles = obstacles; }
    public Maze getMaze() { return maze; }
    public void setMaze(Maze maze) { this.maze = maze; }
    public boolean isEnableGUI() { return enableGUI; }
    public void setEnableGUI(boolean enableGUI) { this.enableGUI = enableGUI; }

    public void addRobot(Robot robot) {
        robots.add(robot);
        robot.setWorld(this);
    }
}