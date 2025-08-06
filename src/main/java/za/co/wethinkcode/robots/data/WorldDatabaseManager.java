package za.co.wethinkcode.robots.data;

import za.co.wethinkcode.robots.Position;
import za.co.wethinkcode.robots.robot.Robot;
import za.co.wethinkcode.robots.obstacle.Obstacle;
import za.co.wethinkcode.robots.world.World;

import java.sql.*;
import java.util.List;

public class WorldDatabaseManager {
    public final Connection connection;

    public WorldDatabaseManager(String dbFile) throws SQLException {
        connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile);
        setupSchema();
    }

    private void setupSchema() throws SQLException {
        Statement stmt = connection.createStatement();

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS worlds (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                height integer,
                width integer
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS robots (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT UNIQUE,
                type TEXT,
                x INTEGER,
                y INTEGER,
                direction TEXT,
                status TEXT,
                world_id INTEGER
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS obstacles (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                x1 INTEGER,
                y1 INTEGER,
                x2 INTEGER,
                y2 INTEGER,
                type TEXT,
                world_id INTEGER
            )
        """);
    }

    public int saveWorld(World world, String name) throws SQLException {
        PreparedStatement ps = connection.prepareStatement("INSERT INTO worlds (name) VALUES (?)", Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, name);
        ps.executeUpdate();
        ResultSet rs = ps.getGeneratedKeys();
        rs.next();
        int worldId = rs.getInt(1);

        saveRobots(world.getBots(), worldId);
        saveObstacles(world.getObstacles(), worldId);

        return worldId;
    }

    private void saveRobots(List<Robot> robots, int worldId) throws SQLException {
        PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO robots (name, type, x, y, direction, status, world_id) VALUES (?, ?, ?, ?, ?, ?, ?)");

        for (Robot r : robots) {
            ps.setString(1, r.getName());
            ps.setString(2, r.getType());
            ps.setInt(3, r.getPosition().getX());
            ps.setInt(4, r.getPosition().getY());
            ps.setString(5, r.getCurrentDirection().toString());
            ps.setString(6, r.getStatus().toString());
            ps.setInt(7, worldId);
            ps.addBatch();
        }
        ps.executeBatch();
    }

    private void saveObstacles(List<Obstacle> obstacles, int worldId) throws SQLException {
        PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO obstacles (x1, y1, x2, y2, type, world_id) VALUES (?, ?, ?, ?, ?, ?)");

        for (Obstacle o : obstacles) {
            ps.setInt(1, o.getBottomRight().getX());
            ps.setInt(2, o.getBottomRight().getY());
            ps.setInt(3, o.getTopLeft().getX());
            ps.setInt(4, o.getTopLeft().getY());
            ps.setString(5, o.getType().toString());
            ps.setInt(6, worldId);
            ps.addBatch();
        }
        ps.executeBatch();
    }

    public void close() throws SQLException {
        connection.close();
    }
}
