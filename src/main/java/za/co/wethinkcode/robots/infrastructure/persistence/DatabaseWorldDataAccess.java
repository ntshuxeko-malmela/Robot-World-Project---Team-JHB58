package za.co.wethinkcode.robots.infrastructure.persistence;

import za.co.wethinkcode.robots.domain.maze.Maze;
import za.co.wethinkcode.robots.domain.robot.IRobotRepository;
import za.co.wethinkcode.robots.domain.world.IWorldDataAccess;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.domain.robot.Robot;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implements IWorldDataAccess for database operations on worlds and obstacles.
 */
public class DatabaseWorldDataAccess implements IWorldDataAccess {
    private final DatabaseConnectionManager connectionManager;
    private final IRobotRepository robotRepository;

    public DatabaseWorldDataAccess(DatabaseConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
        this.robotRepository = new DatabaseRobotRepository(connectionManager);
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

            // Save robots
            robotRepository.saveRobots(world.getRobots(), worldId);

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
        } catch (Exception e) {
            throw new RuntimeException(e);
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
                stmt.setInt(1, o.getTopLeft().getX());
                stmt.setInt(2, o.getTopLeft().getY());
                stmt.setInt(3, o.getBottomRight().getX());
                stmt.setInt(4, o.getBottomRight().getY());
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
            StringBuilder mazeConfig = new StringBuilder();
            for (Obstacle o : obstacles) {
                String typeCode = switch (o.getType()) {
                    case BOTTOMLESS_PIT -> "BP";
                    case MOUNTAIN -> "M";
                    case LAKE -> "L";
                };
                mazeConfig.append(String.format("%s-%d,%d:%d,%d ",
                        typeCode,
                        o.getTopLeft().getX(), o.getTopLeft().getY(),
                        o.getBottomRight().getX(), o.getBottomRight().getY()));
            }
            Maze maze = new Maze(mazeConfig.toString().trim());

            // Create world
            boolean enableGUI = !java.awt.GraphicsEnvironment.isHeadless();
            World loadedWorld = new World(enableGUI, mazeConfig.toString().trim());
            loadedWorld.setWorldheight(height);
            loadedWorld.setWorldwidth(width);

            // Load robots
            List<Robot> robots = robotRepository.loadRobotsForWorld(worldId);
            for (Robot robot : robots) {
                loadedWorld.addRobot(robot);
            }

            return loadedWorld;
        } catch (SQLException e) {
            PersistenceExceptionHandler.handleSQLException("Failed to load world", e);
            return null;
        } catch (Exception e) {
            throw new RuntimeException(e);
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