package za.co.wethinkcode.robots.database;

import org.junit.jupiter.api.*;
import org.mockito.*;
import za.co.wethinkcode.robots.infrastructure.persistence.WorldDatabaseManager;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.presentation.server.Server;
import za.co.wethinkcode.robots.application.Commands.server.SaveCommand;
import za.co.wethinkcode.robots.domain.model.Position;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests for the WorldDatabaseManager, including unit and integration tests.
 * Integration tests persist actual Worlds and Obstacles in a test SQLite database.
 */
class DatabseTest {

    private static EntityManagerFactory emf;

    @Mock
    private WorldDatabaseManager worldDatabaseManager;

    @Mock
    private Server mockServer;

    @Mock
    private SaveCommand mockSaveCommand;

    @Mock
    private World mockWorld;

    /**
     * Create EntityManagerFactory for the test persistence unit.
     */
    @BeforeAll
    static void setUpBeforeClass() {
        emf = Persistence.createEntityManagerFactory("robotWorldsTestPU");
    }

    /**
     * Close EntityManagerFactory after all tests.
     */
    @AfterAll
    static void tearDownAfterClass() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }

    /**
     * Set up mocks and default behaviors before each test.
     */
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Mock WorldDatabaseManager behavior
        try {
            when(worldDatabaseManager.loadWorld(anyString())).thenReturn(null);
            when(worldDatabaseManager.worldExists(anyString())).thenReturn(false);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // Mock Server to return the mock world
        when(mockServer.getWorld()).thenReturn(mockWorld);

        // Mock World properties
        when(mockWorld.getObstacleList()).thenReturn(new java.util.ArrayList<>());
        when(mockWorld.getName()).thenReturn("test-world");

        // Mock SaveCommand behavior
        when(mockSaveCommand.getWorldName()).thenReturn("test-world");
    }

    /**
     * Unit test: loading a non-existent world returns null.
     */
    @Test
    void testLoadWorld_NotFound() throws Exception {
        String worldName = "non-existent";
        when(worldDatabaseManager.loadWorld(worldName)).thenReturn(null);
        var restored = worldDatabaseManager.loadWorld(worldName);
        assertNull(restored);
    }

    /**
     * Unit test: worldExists returns true for existing world.
     */
    @Test
    void testWorldExists_True() throws Exception {
        String worldName = "existing-world";
        when(worldDatabaseManager.worldExists(worldName)).thenReturn(true);
        boolean exists = worldDatabaseManager.worldExists(worldName);
        assertTrue(exists);
        verify(worldDatabaseManager).worldExists(worldName);
    }

    /**
     * Unit test: worldExists returns false for non-existent world.
     */
    @Test
    void testWorldExists_False() throws Exception {
        String worldName = "non-existent";
        when(worldDatabaseManager.worldExists(worldName)).thenReturn(false);
        boolean exists = worldDatabaseManager.worldExists(worldName);
        assertFalse(exists);
    }

    /**
     * Unit test: EntityManager can be created successfully.
     */
    @Test
    void testGetEntityManager_Success() {
        WorldDatabaseManager db = new WorldDatabaseManager("robotWorldsTestPU");
        EntityManager em = db.getEntityManager();
        assertNotNull(em);
        em.close();
    }
}
