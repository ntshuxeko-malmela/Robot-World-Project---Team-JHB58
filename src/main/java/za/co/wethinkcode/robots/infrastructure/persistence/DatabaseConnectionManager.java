package za.co.wethinkcode.robots.infrastructure.persistence;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Manages JPA connections.
 */
public class DatabaseConnectionManager {
    private final EntityManagerFactory emf;

    public DatabaseConnectionManager(String persistenceUnitName) {
        emf = Persistence.createEntityManagerFactory(persistenceUnitName);
    }

    public EntityManagerFactory getEntityManagerFactory() {
        return emf;
    }

    public void close() {
        emf.close();
    }
}