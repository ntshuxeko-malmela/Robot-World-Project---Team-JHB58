package za.co.wethinkcode.robots.infrastructure.persistence;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages database schema migrations.
 * Creates tables and handles schema updates.
 */
public class DatabaseMigrationManager {
    private final DatabaseConnectionManager connectionManager;

    public DatabaseMigrationManager(DatabaseConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    /**
     * Creates or updates the database schema (tables for worlds, obstacles, robots).
     * @throws SQLException If schema creation fails.
     */
    public void migrate() throws SQLException {
        Connection conn = connectionManager.getConnection();
        try (Statement stmt = conn.createStatement()) {
            // Create worlds table
            stmt.execute("CREATE TABLE IF NOT EXISTS worlds (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT UNIQUE NOT NULL, " +
                    "height INTEGER NOT NULL, " +
                    "width INTEGER NOT NULL)");

            // Create obstacles table
            stmt.execute("CREATE TABLE IF NOT EXISTS obstacles (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "x1 INTEGER NOT NULL, " +
                    "y1 INTEGER NOT NULL, " +
                    "x2 INTEGER NOT NULL, " +
                    "y2 INTEGER NOT NULL, " +
                    "type TEXT NOT NULL, " +
                    "world_id INTEGER NOT NULL, " +
                    "FOREIGN KEY (world_id) REFERENCES worlds(id) ON DELETE CASCADE)");

            // Create robots table
            stmt.execute("CREATE TABLE IF NOT EXISTS robots (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT UNIQUE NOT NULL, " +
                    "type TEXT NOT NULL, " +
                    "x INTEGER NOT NULL, " +
                    "y INTEGER NOT NULL, " +
                    "direction TEXT NOT NULL, " +
                    "shields INTEGER NOT NULL DEFAULT 0, " +
                    "shots INTEGER NOT NULL DEFAULT 0, " +
                    "status TEXT NOT NULL DEFAULT 'NORMAL', " +
                    "world_id INTEGER NOT NULL, " +
                    "FOREIGN KEY (world_id) REFERENCES worlds(id) ON DELETE CASCADE)");

            // Indexes for performance
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_worlds_name ON worlds(name)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_obstacles_world_id ON obstacles(world_id)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_robots_world_id ON robots(world_id)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_robots_name ON robots(name)");
        }
    }
}