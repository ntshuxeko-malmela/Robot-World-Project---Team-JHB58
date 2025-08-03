package za.co.wethinkcode.robots.Database;



import za.co.wethinkcode.robots.obstacle.Obstacle;
import za.co.wethinkcode.robots.server.MultiServers;
import za.co.wethinkcode.robots.world.World;

import java.sql.*;

/**
 * RecipeDbDemo shows how to read/write/update/delete data using the example Brewery Database.
 */
public class SaveDatabase
{
    public static final String DISK_DB_URL_PREFIX = "jdbc:sqlite:world.db";
    public MultiServers server;
//    public static final String SEPARATOR = "\t";

//    public static void main( String[] args ) {
//        final SaveDatabase app = new SaveDatabase( args );
//    }

   private String dbUrl;
//    public String getDbUrl(){return dbUrl;}

    public SaveDatabase() throws SQLException {
        this.dbUrl = DISK_DB_URL_PREFIX;
    }
//        processCmdLineArgs( args );
    public void createConnection(){
        try( Connection connection = DriverManager.getConnection( dbUrl )){ // <1>Other ways to get a Connection
            useTheDb( connection );
        }catch( SQLException e ){
            throw new RuntimeException( e );
        }
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(dbUrl);
    }


    public void useTheDb(final Connection connection) throws SQLException {
        // Step 1: Save the world, get its auto-generated ID
        int worldID = createData(connection);

        // Step 2: Get the world object that contains obstacles
        World world = MultiServers.getServer().getWorld();

        // Step 3: Save all obstacles related to that world, linked with worldID
        obstacleData(connection, world, worldID);
    }


    private int createData(final Connection connection)
            throws SQLException {

        try (final PreparedStatement statement = connection.prepareStatement("INSERT INTO world ( size) VALUES (?)")) {
            statement.setInt(1, this.server.getSize());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                } else {
                    throw new SQLException("No world ID returned.");
                }
            }
        }
    }

    private void obstacleData(final Connection connection, World world, int worldID) throws SQLException {
        String obstacleString = this.server.getObstacle(); // e.g. "1,2;3,4"

        if (obstacleString.equalsIgnoreCase("none")) {
            System.out.println("No obstacles to save.");
            return;
        }

        String[] obstacleCoords = obstacleString.split(";");

        try (final PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO obstacles (position, worldID) VALUES (?, ?)")) {

            for (String coord : obstacleCoords) {
                String trimmedCoord = coord.trim();
                if (!trimmedCoord.isEmpty()) {
                    statement.setString(1, trimmedCoord); // e.g., "1,2"
                    statement.setInt(2, worldID);
                    statement.executeUpdate();
                }
            }
        }
    }




//    private void updateData( final Connection connection , MultiServers server)
//            throws SQLException
//    {
//        try( final PreparedStatement stmt = connection.prepareStatement("UPDATE world SET size=? WHERE id= ?")){
//            stmt.setInt(1,server.getSize());
//            stmt.setInt();
//            boolean gotAResultSet = stmt.execute( // return value should be `false` as before
//                    "UPDATE products SET name = \"Sourflat IPA\" WHERE name = \"Lemondrop IPA\""
//            );
//            if( gotAResultSet ){
//                throw new RuntimeException( "Unexpectedly got a SQL resultset." );
//            }else{
//                final int updateCount = stmt.getUpdateCount();
//                if( updateCount == 1 ){
//                    System.out.println( "1 row UPDATED in products" );
//                }else{
//                    throw new RuntimeException( "Expected 1 row to be updated, but got " + updateCount );
//                }
//            }
//        }
//    }
//
//    private void deleteData( final Connection connection )
//            throws SQLException
//    {
//        try( final Statement stmt = connection.createStatement() ){
//            boolean gotAResultSet = stmt.execute( // return value should be `false` as before
//                    "DELETE FROM products WHERE id = 2"
//            );
//            if( gotAResultSet ){
//                throw new RuntimeException( "Unexpectedly got a SQL resultset." );
//            }else{
//                final int updateCount = stmt.getUpdateCount();
//                if( updateCount == 1 ){
//                    System.out.println( "1 row DELETED from products" );
//                }else{
//                    throw new RuntimeException( "Expected 1 row to be deleted, but got " + updateCount );
//                }
//            }
//        }
//    }

//    private void readData( final Connection connection )
//            throws SQLException
//    {
//        try( final PreparedStatement stmt = connection.createStatement() ){
//            boolean gotAResultSet = stmt.execute(
//                    "SELECT p.name productname, i.type, i.name ingredname, r.qty, r.units "
//                            + "FROM products p, recipe_quantities r, ingredients i "
//                            + "WHERE "
//                            + "        productname = 'Buffalo Bay Blonde'"
//                            + "    AND p.id = r.product_id "
//                            + "    AND r.ingredient_id = i.id"
//            );
//            if( ! gotAResultSet ){
//                throw new RuntimeException( "Expected a SQL resultset, but we got an update count instead!" );
//            }
//            try( ResultSet results = stmt.getResultSet() ){
//                int rowNo = 1;
//                while( results.next() ){
//                    final String productName = results.getString( "productname" );
//                    final String ingredType = results.getString( "type" );
//                    final String ingredName = results.getString( "ingredname" );
//                    final int qty = results.getInt( "qty" );
//                    final String units = results.getString( "units" );
//
//                    final StringBuilder b = new StringBuilder( "Row " ).append( rowNo ).append( SEPARATOR )
//                            .append( productName ).append( SEPARATOR )
//                            .append( ingredType ).append( SEPARATOR )
//                            .append( ingredName ).append( SEPARATOR )
//                            .append( qty ).append( SEPARATOR )
//                            .append( units );
//                    System.out.println( b.toString() );
//                }
//            }
//        }
//    }

//    private void processCmdLineArgs( String[] args ){
//        if( args.length == 2 && args[ 0 ].equals( "-f" )){
//            final File dbFile = new File( args[ 1 ] );
//            if( dbFile.exists() ){
//                dbUrl = DISK_DB_URL_PREFIX + args[ 1 ];
//            }else{
//                throw new IllegalArgumentException( "Database file " + dbFile.getName() + " not found." );
//            }
//        }else{
//            throw new RuntimeException( "Expected arguments '-f filenanme' but didn't find it." );
//        }
//    }
}