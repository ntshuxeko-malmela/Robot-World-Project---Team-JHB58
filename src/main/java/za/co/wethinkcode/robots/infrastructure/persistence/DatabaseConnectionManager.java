package za.co.wethinkcode.robots.infrastructure.persistence;

import za.co.wethinkcode.robots.infrastructure.config.Config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DatabaseConnectionManager manages database connections for the robot simulation.
 */
public class DatabaseConnectionManager {
    private Connection connection;

    /**
     * Gets a connection to the database specified in Config.DB_PATH.
     *
     * @return A database Connection object.
     * @throws SQLException If a database access error occurs.
     */
    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            if (Config.DB_PATH == null) {
                throw new SQLException("DB_PATH is not configured. Call Config.loadConfig() first.");
            }
            connection = DriverManager.getConnection("jdbc:sqlite:" + Config.DB_PATH);
            connection.setAutoCommit(false); // Manage transactions manually
        }
        return connection;
    }

    /**
     * Closes the database connection if it is open.
     *
     * @throws SQLException If a database access error occurs.
     */
    public void closeConnection() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.commit();
            connection.close();
        }
    }
}