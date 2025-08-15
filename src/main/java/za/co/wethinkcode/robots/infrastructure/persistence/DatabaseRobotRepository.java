package za.co.wethinkcode.robots.infrastructure.persistence;

import za.co.wethinkcode.robots.domain.robot.IRobotRepository;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.domain.model.Direction;
import za.co.wethinkcode.robots.domain.model.OperationalStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implements RobotRepository for database operations on robots.
 */
public class DatabaseRobotRepository implements IRobotRepository {
    private final DatabaseConnectionManager connectionManager;

    public DatabaseRobotRepository(DatabaseConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public void saveRobots(List<Robot> robots, int worldId) throws PersistenceExceptionHandler.PersistenceException {
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "INSERT INTO robots (name, type, x, y, direction, shields, shots, status, world_id) " +
                             "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            for (Robot robot : robots) {
                stmt.setString(1, robot.getName());
                stmt.setString(2, robot.getType());
                stmt.setInt(3, robot.getPosition().getX());
                stmt.setInt(4, robot.getPosition().getY());
                stmt.setString(5, robot.getCurrentDirection().toString());
                stmt.setInt(6, robot.getShield());
                stmt.setInt(7, robot.getShots());
                stmt.setString(8, robot.getStatus().toString());
                stmt.setInt(9, worldId);
                stmt.addBatch();
            }
            stmt.executeBatch();
        } catch (SQLException e) {
            PersistenceExceptionHandler.handleSQLException("Failed to save robots", e);
        }
    }

    public List<Robot> loadRobotsForWorld(int worldId) throws PersistenceExceptionHandler.PersistenceException {
        List<Robot> robots = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT name, type, x, y, direction, shields, shots, status FROM robots WHERE world_id = ?")) {
            stmt.setInt(1, worldId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String name = rs.getString("name");
                String type = rs.getString("type");
                int x = rs.getInt("x");
                int y = rs.getInt("y");
                Direction direction = Direction.valueOf(rs.getString("direction").toUpperCase());
                int shields = rs.getInt("shields");
                int shots = rs.getInt("shots");
                OperationalStatus status = OperationalStatus.valueOf(rs.getString("status").toUpperCase());

                Robot robot = new Robot(name, type);
                robot.setPosition(new Position(x, y));
                robot.setCurrentDirection(direction);
                robot.setStatus(status);
                robot.setShield(shields);
                robot.setShots(shots);
                robots.add(robot);
            }
        } catch (SQLException e) {
            PersistenceExceptionHandler.handleSQLException("Failed to load robots", e);
        }
        return robots;
    }
}