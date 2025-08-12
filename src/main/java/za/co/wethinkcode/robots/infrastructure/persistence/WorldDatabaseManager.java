package za.co.wethinkcode.robots.infrastructure.persistence;

import za.co.wethinkcode.robots.domain.maze.Maze;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.presentation.server.console.MultiServers;
import za.co.wethinkcode.robots.domain.world.World;

import java.sql.*;
import java.util.List;

public class WorldDatabaseManager {
    public final Connection connection;

    public WorldDatabaseManager(String dbFile) throws SQLException {
        // db file location: src/main/java/za/co/wethinkcode/robots/infrastructure/persistence/robot_world.db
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
            ps.setString(2, r.getType().toString());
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

    public World restoreWorld(final Connection conn, String name) throws SQLException {

        try {
            // Get world size
            PreparedStatement worldStmt = conn.prepareStatement("SELECT height, width FROM worlds WHERE name=?");
            worldStmt.setString(1, name);
            ResultSet result = worldStmt.executeQuery();

            if (!result.next()) {
                System.out.println("World not found.");
                return null;
            }

            int height= result.getInt("height");
            int width= result.getInt("width");
            System.out.println("New world size should be: "+height + ","+ width);
            result.close();
            worldStmt.close();

            // Prepare maze
            Maze maze = new Maze(" "); // avoid random generation
            ObstacleType type = ObstacleType.MOUNTAIN;

            // Get obstacles
            PreparedStatement stment = conn.prepareStatement("SELECT x1, y1, x2, y2, type FROM obstacles WHERE world_id IN (SELECT id FROM worlds WHERE name=?)");
            stment.setString(1, name);
            ResultSet output = stment.executeQuery();

            while (output.next()) {
                int x1 = output.getInt("x1");
                int y1 = output.getInt("y1");
                int x2 = output.getInt("x2");
                int y2 = output.getInt("y2");
                String obstacleType = output.getString("type");

                // Convert string to ObstacleType enum
                ObstacleType obstType = ObstacleType.valueOf(obstacleType.toUpperCase());
                maze.getObstacleList().add(new Obstacle(x1, y1, x2, y2, obstType));
            }

            output.close();
            stment.close();

            // Now create the World once
            boolean enableGUI = !java.awt.GraphicsEnvironment.isHeadless();
            World restoredWorld = new World(enableGUI, maze.toString());
            restoredWorld.setWorldwidth(width);
            restoredWorld.setWorldheight(height);


            MultiServers.setWorldInstance(restoredWorld);

            System.out.println("The new world size is: "+MultiServers.getWorldInstance().getWorldheight()+" ," +MultiServers.getWorldInstance().getWorldwidth());
            return restoredWorld;
        } catch (SQLException e) {
            System.err.println("Error restoring world: " + e.getMessage());
            return null;
        }
    }

    public boolean ifNameExists(final Connection connection, String worldName) throws SQLException {
        try (PreparedStatement state = connection.prepareStatement("SELECT COUNT(*) FROM worlds WHERE name=?")) {
            state.setString(1, worldName);
            ResultSet rs = state.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Error checking world existence: " + e.getMessage());
        }
        return false;
    }

    public void deleteWorldByName(String worldName) {
        String sql = "DELETE FROM worlds WHERE name = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, worldName);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error deleting existing world: " + e.getMessage());
        }
    }
    
    public void close() throws SQLException {
        connection.close();
    }
}
