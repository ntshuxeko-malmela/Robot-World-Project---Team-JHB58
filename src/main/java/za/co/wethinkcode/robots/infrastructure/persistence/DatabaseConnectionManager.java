package za.co.wethinkcode.robots.infrastructure.persistence;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Manages JPA connections.
 */
public class DatabaseConnectionManager {
    private final EntityManagerFactory emf;

    public DatabaseConnectionManager(String persistenceUnitName) throws SQLException {
        try {
            emf = Persistence.createEntityManagerFactory(persistenceUnitName);
        } catch (Exception e) {
            throw new SQLException("Failed to initialize JPA: " + e.getMessage(), e);
        }
    }

    public Connection getConnection() throws SQLException {
        return emf.createEntityManager().unwrap(Connection.class);
    }

    public void closeConnection() throws SQLException {
        emf.close();
    }
}