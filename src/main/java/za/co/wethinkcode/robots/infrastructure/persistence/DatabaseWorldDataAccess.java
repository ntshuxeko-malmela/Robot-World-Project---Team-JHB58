package za.co.wethinkcode.robots.infrastructure.persistence;

import za.co.wethinkcode.robots.domain.maze.Maze;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.IWorldDataAccess;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.domain.model.Position;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implements WorldDataAccess for database operations on worlds and obstacles.
 */
public class DatabaseWorldDataAccess implements IWorldDataAccess {
    private final DatabaseConnectionManager connectionManager;
    private final PersistenceExceptionHandler.PersistenceException exceptionHandler;

    public DatabaseWorldDataAccess(DatabaseConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
        this.exceptionHandler = new PersistenceExceptionHandler.PersistenceException("Database error", null); // Placeholder, use static methods
    }

    @Override
    public void saveWorld(World world, String worldName) throws PersistenceExceptionHandler.PersistenceException {
        Connection conn = null;
        try {
            conn = connectionManager.getConnection();
            conn.setAutoCommit(false);

            // Check if world exists, delete if it does
            if (worldExists(conn, worldName)) {
                deleteWorldByName(conn, worldName);
            }

            // Insert world
            int worldId = insertWorld(conn, world, worldName);

            // Save obstacles
            saveObstacles(conn, world.getObstacles(), worldId);

            // Commit transaction
            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    PersistenceExceptionHandler.handleSQLException("Rollback failed", rollbackEx);
                }
            }
            PersistenceExceptionHandler.handleSQLException("Failed to save world", e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {}
            }
        }
    }

    private boolean worldExists(Connection conn, String worldName) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement("SELECT COUNT(*) FROM worlds WHERE name = ?")) {
            stmt.setString(1, worldName);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    private void deleteWorldByName(Connection conn, String worldName) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM worlds WHERE name = ?")) {
            stmt.setString(1, worldName);
            stmt.executeUpdate();
        }
    }

    private int insertWorld(Connection conn, World world, String worldName) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO worlds (name, height, width) VALUES (?, ?, ?)",
                PreparedStatement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, worldName);
            stmt.setInt(2, world.getWorldheight());
            stmt.setInt(3, world.getWorldwidth());
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
            throw new SQLException("Failed to insert world");
        }
    }

    private void saveObstacles(Connection conn, List<Obstacle> obstacles, int worldId) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO obstacles (x1, y1, x2, y2, type, world_id) VALUES (?, ?, ?, ?, ?, ?)")) {
            for (Obstacle o : obstacles) {
                stmt.setInt(1, o.getBottomRight().getX());
                stmt.setInt(2, o.getBottomRight().getY());
                stmt.setInt(3, o.getTopLeft().getX());
                stmt.setInt(4, o.getTopLeft().getY());
                stmt.setString(5, o.getType().toString());
                stmt.setInt(6, worldId);
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    @Override
    public World loadWorld(String worldName) throws PersistenceExceptionHandler.PersistenceException {
        Connection conn = null;
        try {
            conn = connectionManager.getConnection();
            // Get world dimensions
            PreparedStatement worldStmt = conn.prepareStatement("SELECT id, height, width FROM worlds WHERE name = ?");
            worldStmt.setString(1, worldName);
            ResultSet rs = worldStmt.executeQuery();
            if (!rs.next()) {
                return null; // World not found
            }
            int worldId = rs.getInt("id");
            int height = rs.getInt("height");
            int width = rs.getInt("width");

            // Load obstacles
            List<Obstacle> obstacles = loadObstacles(conn, worldId);

            // Create maze with loaded obstacles
            Maze maze = new Maze(""); // Empty config to avoid random generation
            maze.setObstacles(obstacles); // Assuming Maze has a setter for obstacles

            // Create world
            boolean enableGUI = !java.awt.GraphicsEnvironment.isHeadless();
            World loadedWorld = new World(enableGUI, maze);
            loadedWorld.setWorldheight(height);
            loadedWorld.setWorldwidth(width);

            // Load robots (delegate to DatabaseRobotRepository if separate)
            DatabaseRobotRepository robotRepo = new DatabaseRobotRepository(connectionManager);
            List<Robot> robots = robotRepo.loadRobotsForWorld(worldId);
            for (Robot robot : robots) {
                loadedWorld.addRobot(robot);
            }

            return loadedWorld;
        } catch (SQLException e) {
            PersistenceExceptionHandler.handleSQLException("Failed to load world", e);
            return null;
        }
    }

    private List<Obstacle> loadObstacles(Connection conn, int worldId) throws SQLException {
        List<Obstacle> obstacles = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(
                "SELECT x1, y1, x2, y2, type FROM obstacles WHERE world_id = ?")) {
            stmt.setInt(1, worldId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                int x1 = rs.getInt("x1");
                int y1 = rs.getInt("y1");
                int x2 = rs.getInt("x2");
                int y2 = rs.getInt("y2");
                ObstacleType type = ObstacleType.valueOf(rs.getString("type").toUpperCase());
                obstacles.add(new Obstacle(x1, y1, x2, y2, type));
            }
        }
        return obstacles;
    }
}