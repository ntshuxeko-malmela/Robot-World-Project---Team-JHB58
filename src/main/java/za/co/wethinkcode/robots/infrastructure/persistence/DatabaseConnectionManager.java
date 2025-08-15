package za.co.wethinkcode.robots.infrastructure.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Manages the database connection.
 * Handles establishing and closing connections to the SQLite database.
 */
public class DatabaseConnectionManager {
    private static final String DB_URL = "jdbc:sqlite:robot_worlds.db"; // Adjust path as needed
    private Connection connection;

    public DatabaseConnectionManager() {
        // Load SQLite JDBC driver
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("SQLite JDBC driver not found", e);
        }
    }

    /**
     * Establishes a connection to the database.
     * @return The active Connection object.
     * @throws SQLException If connection fails.
     */
    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL);
        }
        return connection;
    }

    /**
     * Closes the database connection.
     * @throws SQLException If closing fails.
     */
    public void closeConnection() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }
}