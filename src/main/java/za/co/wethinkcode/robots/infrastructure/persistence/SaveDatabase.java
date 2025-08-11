//package za.co.wethinkcode.robots.Database;
//
//
//
//import za.co.wethinkcode.robots.application.Commands.server.SaveCommand;
//import za.co.wethinkcode.robots.maze.Maze;
//import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
//import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
//import za.co.wethinkcode.robots.presentation.server.console.MultiServers;
//import za.co.wethinkcode.robots.application.services.WorldInstanceHelper;
//import za.co.wethinkcode.robots.domain.world.World;
//
//import java.sql.*;
//import java.util.ArrayList;
//import java.util.List;
//
///**
// * RecipeDbDemo shows how to read/write/update/delete data using the example Brewery Database.
// */
//public class SaveDatabase {
//    public static final String DISK_DB_URL_PREFIX = "jdbc:sqlite:world.db";
//    public MultiServers server;
//    public SaveCommand save;
//    private String dbUrl;
//
//
//    public SaveDatabase() throws SQLException {
//        this.dbUrl = DISK_DB_URL_PREFIX;
//    }
//
//
//    public Connection getConnection() throws SQLException {
//        return DriverManager.getConnection(dbUrl);
//    }
//
//
//    public void useTheDb(final Connection connection) throws SQLException {
//        int worldID = createData(connection);
//        World world = MultiServers.getServer().getWorld();
//        obstacleData(connection, world, worldID);
//        restoreWorld(connection, save.getWorldName());
//    }
//
//    public void saveTheWorldByName(final Connection connection) throws SQLException {
//        int worldID = createData(connection);
//        World world = MultiServers.getServer().getWorld();
//        obstacleData(connection, world, worldID);
//    }
//
//    public int createData(final Connection connection)
//            throws SQLException {
//
//        try (final PreparedStatement statement = connection.prepareStatement("INSERT INTO world ( height,width,name) VALUES (?,?,?)")) {
//            statement.setInt(1, this.server.getHeight());
//            statement.setInt(2,this.server.getWidth());
//            statement.setString(3, save.getWorldName());
//            statement.executeUpdate();
//
//            try (ResultSet keys = statement.getGeneratedKeys()) {
//                if (keys.next()) {
//                    return keys.getInt(1);
//                } else {
//                    throw new SQLException("No world ID returned.");
//                }
//            }
//        }
//    }
//
//    public int getData() {
//        try (Connection connection = getConnection()) {
//            return createData(connection);
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//        return 0;
//    }
//
//    public void obstacleData(final Connection connection, World world, int worldID) throws SQLException {
//        String obstacleString = this.server.getObstacle(); // e.g. "1,2;3,4"
//
//        if (obstacleString.equalsIgnoreCase("none")) {
//            System.out.println("No obstacles to save.");
//            return;
//        }
//
//        String[] obstacleCoords = obstacleString.split(";");
//
//        try (final PreparedStatement statement = connection.prepareStatement(
//                "INSERT INTO obstacles (position, worldID) VALUES (?, ?)")) {
//
//            for (String coord : obstacleCoords) {
//                String trimmedCoord = coord.trim();
//                if (!trimmedCoord.isEmpty()) {
//                    statement.setString(1, trimmedCoord); // e.g., "1,2"
//                    statement.setInt(2, worldID);
//                    statement.executeUpdate();
//                }
//            }
//        }
//    }
//
//
//}
//
//
//
