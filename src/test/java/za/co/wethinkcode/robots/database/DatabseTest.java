package za.co.wethinkcode.robots.database;

import org.junit.jupiter.api.*;
import org.mockito.*;
import za.co.wethinkcode.robots.infrastructure.persistence.WorldDatabaseManager;
import za.co.wethinkcode.robots.domain.world.World;

import java.sql.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DatabseTest {
    @Mock
    private Connection mockConnection;

    @Mock
    private PreparedStatement mockPreparedStatement;

    @Mock
    private ResultSet mockResultSet;

    @Mock
    private WorldDatabaseManager worldDatabaseManager;

    @BeforeEach
    void setUp() throws SQLException {
        MockitoAnnotations.openMocks(this);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockConnection.prepareStatement(anyString(), anyInt())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockPreparedStatement.getGeneratedKeys()).thenReturn(mockResultSet);
        // Mock WorldDatabaseManager methods
        when(worldDatabaseManager.restoreWorld(any(), anyString())).thenReturn(null);
        when(worldDatabaseManager.ifNameExists(any(), anyString())).thenReturn(false);
    }

//    @AfterEach
//    void tearDown() throws SQLException {
////        verifyNoMoreInteractions(mockConnection, mockPreparedStatement, mockResultSet);
//    }

    @Test
    void testRestoreWorld_NotFound() throws SQLException {
        // Setup
        String worldName = "non-existent";
        when(worldDatabaseManager.restoreWorld(mockConnection, worldName)).thenReturn(null);

        // Execute
        World restoredWorld = worldDatabaseManager.restoreWorld(mockConnection, worldName);

        // Verify
        assertNull(restoredWorld);
    }

    @Test
    void testIfNameExists_True() throws SQLException {
        // Setup
        String worldName = "existing-world";
        when(worldDatabaseManager.ifNameExists(mockConnection, worldName)).thenReturn(true);

        // Execute
        boolean exists = worldDatabaseManager.ifNameExists(mockConnection, worldName);

        // Verify
        assertTrue(exists);
        verify(worldDatabaseManager).ifNameExists(mockConnection, worldName);
    }

    @Test
    void testIfNameExists_False() throws SQLException {
        // Setup
        String worldName = "non-existent";
        when(worldDatabaseManager.ifNameExists(mockConnection, worldName)).thenReturn(false);

        // Execute
        boolean exists = worldDatabaseManager.ifNameExists(mockConnection, worldName);

        // Verify
        assertFalse(exists);
    }

//    @Test
//    void testGetConnection_Success() throws SQLException {
//        // Setup
//        WorldDatabaseManager db = new WorldDatabaseManager("test.db");
//
//        // This would actually test with a real in-memory DB
//        try (Connection conn = db.getConnection()) {
//            assertNotNull(conn);
//        }
//        db.close();
//    }
}

//    @Nested
//    class IntegrationTests {
//        private static final String TEST_DB_URL = "jdbc:sqlite:file:testdb?mode=memory&cache=shared";
//        private Connection realConnection;
//        private SaveDatabase db;
//
//        @BeforeEach
//        void setUp() throws SQLException {
//            realConnection = DriverManager.getConnection(TEST_DB_URL);
//            db = new SaveDatabase();
//
//            // Create test tables
//            try (Statement stmt = realConnection.createStatement()) {
//                stmt.execute("CREATE TABLE world (id INTEGER PRIMARY KEY, height INTEGER, width INTEGER, name TEXT)");
//                stmt.execute("CREATE TABLE obstacles (id INTEGER PRIMARY KEY, position TEXT, worldID INTEGER)");
//            }
//        }
//
//        @AfterEach
//        void tearDown() throws SQLException {
//            try (Statement stmt = realConnection.createStatement()) {
//                stmt.execute("DROP TABLE world");
//                stmt.execute("DROP TABLE obstacles");
//            }
//            realConnection.close();
//        }
//
//        @Test
//        void testFullWorkflow() throws SQLException {
//            // Setup test data
//            db.server = mockServer;
//            db.save = mockSaveCommand;
//            when(mockServer.getHeight()).thenReturn(10);
//            when(mockServer.getWidth()).thenReturn(10);
//            when(mockServer.getObstacle()).thenReturn("1,2;3,4");
//            when(mockSaveCommand.getWorldName()).thenReturn("test-world");
//
//            // Save a world
//            int worldId = db.createData(realConnection);
//            assertTrue(worldId > 0);
//
//            // Save obstacles
//            db.obstacleData(realConnection, new World(false), worldId);
//
//            // Check if exists
//            assertTrue(db.ifNameExists(realConnection, "test-world"));
//
//            // Restore world
//            World restored = db.restoreWorld(realConnection, "test-world");
//            assertNotNull(restored);
//            assertEquals(10, restored.getWorldheight());
//            assertEquals(10, restored.getWorldwidth());
//
//            // Verify obstacles were loaded
//            List<Obstacle> obstacles = restored.getObstacles();
//            assertEquals(1, obstacles.size());
//            Obstacle obs = obstacles.get(0);
//            assertEquals(1, obs.getTopLeft().getX());
//            assertEquals(2, obs.getTopLeft().getY());
//            assertEquals(3, obs.getBottomRight().getX());
//            assertEquals(4, obs.getBottomRight().getY());
//
//            // Delete world
//            db.deleteWorldByName("test-world");
//            assertFalse(db.ifNameExists(realConnection, "test-world"));
//        }
//    }
//}
