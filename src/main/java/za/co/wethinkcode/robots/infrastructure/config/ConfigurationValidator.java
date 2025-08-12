package za.co.wethinkcode.robots.infrastructure.config;

import za.co.wethinkcode.robots.domain.robot.RobotType;
import java.util.Arrays;
import java.util.Properties;

/**
 * ConfigurationValidator validates configuration properties to ensure they are present and valid.
 */
public class ConfigurationValidator {

    /**
     * Validates the given properties against required configuration rules.
     *
     * @param properties The Properties object to validate.
     * @throws IllegalArgumentException If any property is missing or invalid.
     */
    public void validate(Properties properties) throws IllegalArgumentException {
        validateRequiredProperties(properties);
        validateNumericProperties(properties);
        validateHost(properties);
        validatePort(properties);
        validateObstacleMode(properties);
        validateDbPath(properties);
        validateRobotTypeConstraints(properties);
    }

    private void validateRequiredProperties(Properties properties) {
        String[] requiredKeys = {
                "HEIGHT", "WIDTH", "HOST", "PORT", "VISIBILITY",
                "REPAIR_DURATION", "RELOAD_DURATION", "MAX_SHIELD", "MAX_SHOTS", "OBSTACLE_MODE", "DB_PATH"
        };
        for (String key : requiredKeys) {
            if (!properties.containsKey(key) || properties.getProperty(key).trim().isEmpty()) {
                throw new IllegalArgumentException("Missing or empty configuration property: " + key);
            }
        }
    }

    private void validateNumericProperties(Properties properties) {
        String[] numericKeys = {
                "HEIGHT", "WIDTH", "VISIBILITY", "REPAIR_DURATION",
                "RELOAD_DURATION", "MAX_SHIELD", "MAX_SHOTS"
        };
        for (String key : numericKeys) {
            try {
                int value = Integer.parseInt(properties.getProperty(key));
                if (value <= 0) {
                    throw new IllegalArgumentException(key + " must be a positive integer");
                }
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(key + " must be a valid integer");
            }
        }
    }

    private void validateHost(Properties properties) {
        String host = properties.getProperty("HOST");
        if (host == null || host.trim().isEmpty()) {
            throw new IllegalArgumentException("HOST must be a non-empty string");
        }
    }

    private void validatePort(Properties properties) {
        try {
            int port = Integer.parseInt(properties.getProperty("PORT"));
            if (port < 1024 || port > 65535) {
                throw new IllegalArgumentException("PORT must be between 1024 and 65535");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("PORT must be a valid integer");
        }
    }

    private void validateObstacleMode(Properties properties) {
        String mode = properties.getProperty("OBSTACLE_MODE");
        String[] validModes = {"NONE", "STATIC", "DYNAMIC"};
        if (!Arrays.asList(validModes).contains(mode)) {
            throw new IllegalArgumentException("OBSTACLE_MODE must be one of: " + String.join(", ", validModes));
        }
    }

    private void validateDbPath(Properties properties) {
        String dbPath = properties.getProperty("DB_PATH");
        if (dbPath == null || dbPath.trim().isEmpty()) {
            throw new IllegalArgumentException("DB_PATH must be a non-empty string");
        }
    }

    private void validateRobotTypeConstraints(Properties properties) {
        int maxShots = Integer.parseInt(properties.getProperty("MAX_SHOTS"));
        int maxShield = Integer.parseInt(properties.getProperty("MAX_SHIELD"));
        int hitbotShots = RobotType.HITBOT.getDefaultShots(); // 5
        int hitbotShields = RobotType.HITBOT.getDefaultShields(); // 5
        if (maxShots < hitbotShots) {
            throw new IllegalArgumentException("MAX_SHOTS (" + maxShots + ") must be at least " + hitbotShots + " for RobotType.HITBOT");
        }
        if (maxShield < hitbotShields) {
            throw new IllegalArgumentException("MAX_SHIELD (" + maxShield + ") must be at least " + hitbotShields + " for RobotType.HITBOT");
        }
    }
}