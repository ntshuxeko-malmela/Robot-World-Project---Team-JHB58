package za.co.wethinkcode.robots.infrastructure.persistence;

import za.co.wethinkcode.robots.domain.maze.Maze;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.IWorldDataAccess;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.presentation.server.console.MultiServers;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * WorldDatabaseManager handles persistence operations for World entities, including schema setup.
 * Implements IWorldDataAccess for test compatibility.
 */
public class WorldDatabaseManager implements IWorldDataAccess {
    private final Connection connection;
    private final DatabaseRobotRepository robotRepository;

    public WorldDatabaseManager(String dbFile) throws SQLException {
        connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile);
        robotRepository = new DatabaseRobotRepository(new DatabaseConnectionManager() {
            @Override
            public Connection getConnection() throws SQLException {
                return connection;
            }
            @Override
            public void closeConnection() throws SQLException {
                // Do not close, managed by WorldDatabaseManager
            }
        });
        setupSchema();
    }

    /**
     * Returns the database connection.
     * @return The Connection object.
     * @throws SQLException If a database error occurs.
     */
    public Connection getConnection() throws SQLException {
        return connection;
    }

    /**
     * Sets up the database schema for worlds, robots, and obstacles.
     * @throws SQLException If a database error occurs.
     */
    private void setupSchema() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS worlds (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL UNIQUE,
                    height INTEGER,
                    width INTEGER
                )
            """);
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS robots (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT UNIQUE,
                    type TEXT,
                    x INTEGER,
                    y INTEGER,
                    direction TEXT,
                    status TEXT,
                    max_shields INTEGER,
                    max_shots INTEGER,
                    world_id INTEGER,
                    FOREIGN KEY (world_id) REFERENCES worlds(id) ON DELETE CASCADE
                )
            """);
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS obstacles (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    x1 INTEGER,
                    y1 INTEGER,
                    x2 INTEGER,
                    y2 INTEGER,
                    type TEXT,
                    world_id INTEGER,
                    FOREIGN KEY (world_id) REFERENCES worlds(id) ON DELETE CASCADE
                )
            """);
        }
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
        try {
            connection.setAutoCommit(false);
            try {
                // Check if world exists, delete if it does
                if (ifNameExists(connection, name)) {
                    deleteWorldByName(name);
                }

                // Insert world
                int worldId = insertWorld(world, name);

                // Save obstacles
                saveObstacles(world.getObstacles(), worldId);

                // Save robots
                robotRepository.saveRobots(world.getRobots(), worldId);

                connection.commit();
            } catch (SQLException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackEx) {
                    throw new PersistenceExceptionHandler.PersistenceException("Rollback failed", rollbackEx);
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
        return restoreWorld(connection, name);
    }

    /**
     * Restores a world from the database by name, setting it as the current world instance.
     *
     * @param conn The database connection.
     * @param name The name of the world to restore.
     * @return The restored World object, or null if not found.
     * @throws PersistenceExceptionHandler.PersistenceException If a database error occurs.
     */
    public World restoreWorld(Connection conn, String name) throws PersistenceExceptionHandler.PersistenceException {
        try {
            // Get world dimensions
            try (PreparedStatement worldStmt = conn.prepareStatement("SELECT id, height, width FROM worlds WHERE name = ?")) {
                worldStmt.setString(1, name);
                try (ResultSet rs = worldStmt.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("World not found.");
                        return null;
                    }
                    int worldId = rs.getInt("id");
                    int height = rs.getInt("height");
                    int width = rs.getInt("width");

                    // Load obstacles
                    List<Obstacle> obstacles = loadObstacles(worldId);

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

                    // Create world
                    boolean enableGUI = !java.awt.GraphicsEnvironment.isHeadless();
                    World restoredWorld = new World(enableGUI, mazeConfig.toString().trim());
                    restoredWorld.setWorldheight(height);
                    restoredWorld.setWorldwidth(width);

                    // Load robots
                    List<Robot> robots = robotRepository.loadRobotsForWorld(worldId);
                    for (Robot robot : robots) {
                        restoredWorld.addRobot(robot);
                    }

                    // Set as current world instance
                    MultiServers.setWorldInstance(restoredWorld);
                    System.out.println("The new world size is: " + restoredWorld.getWorldheight() + "," + restoredWorld.getWorldwidth());

                    return restoredWorld;
                }
            }
        } catch (SQLException e) {
            throw new PersistenceExceptionHandler.PersistenceException("Error restoring world: " + e.getMessage(), e);
        }
    }

    /**
     * Checks if a world with the given name exists.
     * @param conn The database connection.
     * @param worldName The name of the world.
     * @return true if the world exists, false otherwise.
     * @throws SQLException If a database error occurs.
     */
    public boolean ifNameExists(Connection conn, String worldName) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement("SELECT COUNT(*) FROM worlds WHERE name = ?")) {
            stmt.setString(1, worldName);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Deletes a world by name, cascading to robots and obstacles.
     * @param worldName The name of the world to delete.
     * @throws SQLException If a database error occurs.
     */
    public void deleteWorldByName(String worldName) throws SQLException {
        try (PreparedStatement stmt = connection.prepareStatement("DELETE FROM worlds WHERE name = ?")) {
            stmt.setString(1, worldName);
            stmt.executeUpdate();
        }
    }

    /**
     * Inserts a world into the database and returns its ID.
     * @param world The world to insert.
     * @param worldName The name of the world.
     * @return The generated world ID.
     * @throws SQLException If a database error occurs.
     */
    private int insertWorld(World world, String worldName) throws SQLException {
        try (PreparedStatement stmt = connection.prepareStatement(
                "INSERT INTO worlds (name, height, width) VALUES (?, ?, ?)",
                PreparedStatement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, worldName);
            stmt.setInt(2, world.getWorldheight());
            stmt.setInt(3, world.getWorldwidth());
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new SQLException("Failed to insert world");
            }
        }
    }

    /**
     * Saves obstacles for a world.
     * @param obstacles The list of obstacles to save.
     * @param worldId The ID of the world.
     * @throws SQLException If a database error occurs.
     */
    private void saveObstacles(List<Obstacle> obstacles, int worldId) throws SQLException {
        try (PreparedStatement stmt = connection.prepareStatement(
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

    /**
     * Loads obstacles for a world.
     * @param worldId The ID of the world.
     * @return The list of obstacles.
     * @throws SQLException If a database error occurs.
     */
    private List<Obstacle> loadObstacles(int worldId) throws SQLException {
        List<Obstacle> obstacles = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement(
                "SELECT x1, y1, x2, y2, type FROM obstacles WHERE world_id = ?")) {
            stmt.setInt(1, worldId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int x1 = rs.getInt("x1");
                    int y1 = rs.getInt("y1");
                    int x2 = rs.getInt("x2");
                    int y2 = rs.getInt("y2");
                    ObstacleType type = ObstacleType.valueOf(rs.getString("type").toUpperCase());
                    obstacles.add(new Obstacle(x1, y1, x2, y2, type));
                }
            }
        }
        return obstacles;
    }

    /**
     * Closes the database connection.
     * @throws SQLException If a database error occurs.
     */
    public void close() throws SQLException {
        connection.close();
    }
}