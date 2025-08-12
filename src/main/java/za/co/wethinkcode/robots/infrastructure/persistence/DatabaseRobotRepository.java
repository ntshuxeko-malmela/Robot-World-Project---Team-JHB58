package za.co.wethinkcode.robots.infrastructure.persistence;

import za.co.wethinkcode.robots.domain.model.Direction;
import za.co.wethinkcode.robots.domain.model.OperationalStatus;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.robot.RobotType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseRobotRepository handles persistence operations for Robot entities.
 */
public class DatabaseRobotRepository {
    private final DatabaseConnectionManager connectionManager;

    public DatabaseRobotRepository(DatabaseConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    /**
     * Saves a robot to the database for a given world.
     *
     * @param worldId The ID of the world the robot belongs to.
     * @param robot   The robot to save.
     * @throws PersistenceExceptionHandler.PersistenceException If a database error occurs.
     */
    public void saveRobot(long worldId, Robot robot) throws PersistenceExceptionHandler.PersistenceException {
        try (Connection conn = connectionManager.getConnection()) {
            try (PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO robots (world_id, name, type, x, y, direction, shields, max_shields, shots, max_shots, status) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                stmt.setLong(1, worldId);
                stmt.setString(2, robot.getName());
                stmt.setString(3, robot.getType().toString());
                stmt.setInt(4, robot.getPosition().getX());
                stmt.setInt(5, robot.getPosition().getY());
                stmt.setString(6, robot.getCurrentDirection().toString());
                stmt.setInt(7, robot.getShield());
                stmt.setInt(8, robot.getType().getDefaultShields());
                stmt.setInt(9, robot.getShots());
                stmt.setInt(10, robot.getType().getDefaultShots());
                stmt.setString(11, robot.getStatus().toString());
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            throw new PersistenceExceptionHandler.PersistenceException("Failed to save robot", e);
        }
    }

    /**
     * Loads all robots for a given world ID.
     *
     * @param worldId The ID of the world.
     * @return A list of robots in the world.
     * @throws PersistenceExceptionHandler.PersistenceException If a database error occurs.
     */
    public List<Robot> loadRobotsForWorld(long worldId) throws PersistenceExceptionHandler.PersistenceException {
        List<Robot> robots = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection()) {
            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT name, type, x, y, direction, shields, max_shields, shots, max_shots, status " +
                            "FROM robots WHERE world_id = ?")) {
                stmt.setLong(1, worldId);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        Robot robot = new Robot(
                                rs.getString("name"),
                                RobotType.fromString(rs.getString("type")),
                                rs.getInt("shields"),
                                rs.getInt("shots")
                        );
                        robot.setPosition(new Position(rs.getInt("x"), rs.getInt("y")));
                        robot.setCurrentDirection(Direction.valueOf(rs.getString("direction")));
                        robot.setStatus(OperationalStatus.valueOf(rs.getString("status")));
                        robots.add(robot);
                    }
                }
            }
        } catch (SQLException e) {
            throw new PersistenceExceptionHandler.PersistenceException("Failed to load robots", e);
        }
        return robots;
    }
}