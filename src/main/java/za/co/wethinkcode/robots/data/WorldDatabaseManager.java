package za.co.wethinkcode.robots.data;

import java.sql.*;
import java.util.List;
import za.co.wethinkcode.robots.robot.Robot;
import za.co.wethinkcode.robots.obstacle.Obstacle;
import za.co.wethinkcode.robots.obstacle.ObstacleType;
import za.co.wethinkcode.robots.world.World;

public class WorldDatabaseManager {
    private final Connection connection;

    public WorldDatabaseManager(String dbUrl) throws SQLException {
        connection = DriverManager.getConnection(dbUrl);
    }

    public int saveWorld(World world, String worldName) throws SQLException {
        String insertWorld = "INSERT INTO worlds (name) VALUES (?)";
        PreparedStatement worldStmt = connection.prepareStatement(insertWorld, Statement.RETURN_GENERATED_KEYS);
        worldStmt.setString(1, worldName);
        worldStmt.executeUpdate();
        ResultSet rs = worldStmt.getGeneratedKeys();
        rs.next();
        int worldId = rs.getInt(1);

        saveRobots(world.getBots(), worldId);
        saveObstacles(world.getObstacles(), worldId);

        return worldId;
    }

    private void saveRobots(List<Robot> robots, int worldId) throws SQLException {
        String insert = "INSERT INTO robots (name, type, x, y, direction, status, world_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement stmt = connection.prepareStatement(insert);
        for (Robot robot : robots) {
            stmt.setString(1, robot.getName());
            stmt.setString(2, robot.getType());
            stmt.setInt(3, robot.getPosition().getX());
            stmt.setInt(4, robot.getPosition().getY());
            stmt.setString(5, robot.getCurrentDirection().toString());
            stmt.setString(6, robot.getStatus().toString());
            stmt.setInt(7, worldId);
            stmt.addBatch();
        }
        stmt.executeBatch();
    }

    private void saveObstacles(List<Obstacle> obstacles, int worldId) throws SQLException {
        String insert = "INSERT INTO obstacles (x1, y1, x2, y2, type, world_id) VALUES (?, ?, ?, ?, ?, ?)";
        PreparedStatement stmt = connection.prepareStatement(insert);
        for (Obstacle obs : obstacles) {
            stmt.setInt(1, obs.getBottomRight().getX());
            stmt.setInt(2, obs.getBottomRight().getY());
            stmt.setInt(3, obs.getBottomRight().getX());
            stmt.setInt(4, obs.getBottomRight().getY());
            stmt.setString(5, obs.getType().toString());
            stmt.setInt(6, worldId);
            stmt.addBatch();
        }
        stmt.executeBatch();
    }

    public void close() throws SQLException {
        connection.close();
    }
}

