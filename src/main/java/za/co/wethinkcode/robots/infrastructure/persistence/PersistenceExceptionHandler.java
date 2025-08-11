package za.co.wethinkcode.robots.infrastructure.persistence;

import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Handles persistence-related exceptions.
 * Provides centralized error handling for database operations.
 */
public class PersistenceExceptionHandler {
    private static final Logger LOGGER = Logger.getLogger(PersistenceExceptionHandler.class.getName());

    /**
     * Handles a SQLException by logging and wrapping it in a PersistenceException.
     * @param message Error message.
     * @param e The SQLException.
     * @throws PersistenceException Wrapped exception.
     */
    public static void handleSQLException(String message, SQLException e) throws PersistenceException {
        LOGGER.log(Level.SEVERE, message, e);
        throw new PersistenceException(message, e);
    }

    /**
     * Custom exception for persistence errors.
     */
    public static class PersistenceException extends RuntimeException {
        public PersistenceException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}