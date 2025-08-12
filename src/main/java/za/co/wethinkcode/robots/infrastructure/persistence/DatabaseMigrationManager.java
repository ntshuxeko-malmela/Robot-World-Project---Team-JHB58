package za.co.wethinkcode.robots.infrastructure.persistence;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * DatabaseMigrationManager handles database schema creation and migrations.
 */
public class DatabaseMigrationManager {
    private final DatabaseConnectionManager connectionManager;

    public DatabaseMigrationManager(DatabaseConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    /**
     * Creates the necessary database tables and indices if they do not exist.
     *
     * @throws SQLException If a database error occurs.
     */
    public void migrate() throws SQLException {
        try (Connection conn = connectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try (Statement stmt = conn.createStatement()) {
                System.out.println("Creating worlds table");
                stmt.execute("CREATE TABLE IF NOT EXISTS worlds (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "name TEXT NOT NULL UNIQUE," +
                        "width INTEGER NOT NULL," +
                        "height INTEGER NOT NULL)");

                System.out.println("Creating obstacles table");
                stmt.execute("CREATE TABLE IF NOT EXISTS obstacles (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "world_id INTEGER NOT NULL," +
                        "top_left_x INTEGER NOT NULL," +
                        "top_left_y INTEGER NOT NULL," +
                        "bottom_right_x INTEGER NOT NULL," +
                        "bottom_right_y INTEGER NOT NULL," +
                        "type TEXT NOT NULL," +
                        "FOREIGN KEY (world_id) REFERENCES worlds(id) ON DELETE CASCADE)");

                System.out.println("Creating robots table");
                stmt.execute("CREATE TABLE IF NOT EXISTS robots (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "world_id INTEGER NOT NULL," +
                        "name TEXT NOT NULL," +
                        "type TEXT NOT NULL," +
                        "x INTEGER NOT NULL," +
                        "y INTEGER NOT NULL," +
                        "direction TEXT NOT NULL," +
                        "shields INTEGER NOT NULL," +
                        "max_shields INTEGER NOT NULL," +
                        "shots INTEGER NOT NULL," +
                        "max_shots INTEGER NOT NULL," +
                        "status TEXT NOT NULL," +
                        "FOREIGN KEY (world_id) REFERENCES worlds(id) ON DELETE CASCADE," +
                        "UNIQUE (world_id, name))");

                System.out.println("Creating worlds index");
                stmt.execute("CREATE INDEX IF NOT EXISTS idx_worlds_name ON worlds(name)");
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }
}