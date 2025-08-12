package za.co.wethinkcode.robots.infrastructure.persistence;

import za.co.wethinkcode.robots.domain.maze.Maze;
import za.co.wethinkcode.robots.domain.world.IWorldDataAccess;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;

import java.sql.*;
import java.util.List;

/**
 * DatabaseWorldDataAccess handles persistence operations for World entities.
 */
public class DatabaseWorldDataAccess implements IWorldDataAccess {
    private final DatabaseConnectionManager connectionManager;
    private final DatabaseRobotRepository robotRepository;

    public DatabaseWorldDataAccess(DatabaseConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
        this.robotRepository = new DatabaseRobotRepository(connectionManager);
    }

    /**
     * Saves a world and its associated data to the database.
     *
     * @param world The world to save.
     * @param name  The name of the world.
     * @throws PersistenceExceptionHandler.PersistenceException If a database error occurs.
     */
    @Override
    public void saveWorld(World world, String name) throws PersistenceExceptionHandler.PersistenceException {
        try (Connection conn = connectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Delete existing world data
                try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM obstacles WHERE world_id = (SELECT id FROM worlds WHERE name = ?)")) {
                    stmt.setString(1, name);
                    stmt.executeUpdate();
                }
                try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM robots WHERE world_id = (SELECT id FROM worlds WHERE name = ?)")) {
                    stmt.setString(1, name);
                    stmt.executeUpdate();
                }
                try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM worlds WHERE name = ?")) {
                    stmt.setString(1, name);
                    stmt.executeUpdate();
                }

                // Insert world
                long worldId;
                try (PreparedStatement stmt = conn.prepareStatement("INSERT INTO worlds (name, width, height) VALUES (?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                    stmt.setString(1, name);
                    stmt.setInt(2, world.getWorldwidth());
                    stmt.setInt(3, world.getWorldheight());
                    stmt.executeUpdate();
                    try (ResultSet rs = stmt.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException("Failed to retrieve world ID");
                        }
                        worldId = rs.getLong(1);
                    }
                }

                // Insert obstacles
                for (Obstacle obstacle : world.getMaze().getObstacleList()) {
                    try (PreparedStatement stmt = conn.prepareStatement(
                            "INSERT INTO obstacles (world_id, top_left_x, top_left_y, bottom_right_x, bottom_right_y, type) VALUES (?, ?, ?, ?, ?, ?)")) {
                        stmt.setLong(1, worldId);
                        stmt.setInt(2, obstacle.getTopLeft().getX());
                        stmt.setInt(3, obstacle.getTopLeft().getY());
                        stmt.setInt(4, obstacle.getBottomRight().getX());
                        stmt.setInt(5, obstacle.getBottomRight().getY());
                        stmt.setString(6, obstacle.getType().toString());
                        stmt.executeUpdate();
                    }
                }

                // Insert robots
                for (Robot robot : world.getRobots()) {
                    robotRepository.saveRobot(worldId, robot);
                }

                conn.commit();
            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw new PersistenceExceptionHandler.PersistenceException("Rollback failed", ex);
                }
                throw new PersistenceExceptionHandler.PersistenceException("Failed to save world", e);
            }
        } catch (SQLException e) {
            throw new PersistenceExceptionHandler.PersistenceException("Failed to get connection", e);
        }
    }

    /**
     * Loads a world from the database by name.
     *
     * @param name The name of the world to load.
     * @return The loaded World object, or null if not found.
     * @throws PersistenceExceptionHandler.PersistenceException If a database error occurs.
     */
    @Override
    public World loadWorld(String name) throws PersistenceExceptionHandler.PersistenceException {
        try (Connection conn = connectionManager.getConnection()) {
            World world = null;
            try (PreparedStatement stmt = conn.prepareStatement("SELECT width, height FROM worlds WHERE name = ?")) {
                stmt.setString(1, name);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        world = new World(false, "");
                        world.setWorldwidth(rs.getInt("width"));
                        world.setWorldheight(rs.getInt("height"));
                    }
                }
            }

            if (world != null) {
                // Load obstacles
                try (PreparedStatement stmt = conn.prepareStatement("SELECT top_left_x, top_left_y, bottom_right_x, bottom_right_y, type FROM obstacles WHERE world_id = (SELECT id FROM worlds WHERE name = ?)")) {
                    stmt.setString(1, name);
                    try (ResultSet rs = stmt.executeQuery()) {
                        Maze maze = world.getMaze();
                        while (rs.next()) {
                            Obstacle obstacle = new Obstacle(
                                    rs.getInt("top_left_x"),
                                    rs.getInt("top_left_y"),
                                    rs.getInt("bottom_right_x"),
                                    rs.getInt("bottom_right_y"),
                                    ObstacleType.valueOf(rs.getString("type"))
                            );
                            maze.getObstacleList().add(obstacle);
                        }
                    }
                }

                // Load robots
                long worldId;
                try (PreparedStatement stmt = conn.prepareStatement("SELECT id FROM worlds WHERE name = ?")) {
                    stmt.setString(1, name);
                    try (ResultSet rs = stmt.executeQuery()) {
                        if (rs.next()) {
                            worldId = rs.getLong("id");
                        } else {
                            throw new SQLException("World not found");
                        }
                    }
                }
                List<Robot> loadedRobots = robotRepository.loadRobotsForWorld(worldId);
                world.getRobots().clear();
                for (Robot robot : loadedRobots) {
                    world.addRobot(robot);
                }
            }

            return world;
        } catch (SQLException e) {
            throw new PersistenceExceptionHandler.PersistenceException("Failed to load world", e);
        }
    }
}