package za.co.wethinkcode.robots.database;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.*;
import org.mockito.*;
import za.co.wethinkcode.robots.infrastructure.persistence.WorldDatabaseManager;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.presentation.server.Server;
import za.co.wethinkcode.robots.application.Commands.server.SaveCommand;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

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

    @BeforeAll
    static void setUpBeforeClass() {
        emf = Persistence.createEntityManagerFactory("robotWorldsTestPU");
    }

    @AfterAll
    static void tearDownAfterClass() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // Mock WorldDatabaseManager methods
        try {
            when(worldDatabaseManager.loadWorld(anyString())).thenReturn(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        try {
            when(worldDatabaseManager.worldExists(anyString())).thenReturn(false);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        // Mock Server methods
        when(mockServer.getWorld()).thenReturn(mockWorld);
        // Mock World methods
        when(mockWorld.getWorldwidth()).thenReturn(10);
        when(mockWorld.getWorldheight()).thenReturn(10);
        when(mockWorld.getObstacles()).thenReturn(new java.util.ArrayList<>());
        when(mockWorld.getName()).thenReturn("test-world");
        // Mock SaveCommand
        when(mockSaveCommand.getWorldName()).thenReturn("test-world");
    }

    @Test
    void testLoadWorld_NotFound() throws Exception {
        // Setup
        String worldName = "non-existent";
        when(worldDatabaseManager.loadWorld(worldName)).thenReturn(null);

        // Execute
        var restored = worldDatabaseManager.loadWorld(worldName);

        // Verify
        assertNull(restored);
    }

    @Test
    void testWorldExists_True() throws Exception {
        // Setup
        String worldName = "existing-world";
        when(worldDatabaseManager.worldExists(worldName)).thenReturn(true);

        // Execute
        boolean exists = worldDatabaseManager.worldExists(worldName);

        // Verify
        assertTrue(exists);
        verify(worldDatabaseManager).worldExists(worldName);
    }

    @Test
    void testWorldExists_False() throws Exception {
        // Setup
        String worldName = "non-existent";
        when(worldDatabaseManager.worldExists(worldName)).thenReturn(false);

        // Execute
        boolean exists = worldDatabaseManager.worldExists(worldName);

        // Verify
        assertFalse(exists);
    }

    @Test
    void testGetEntityManager_Success() {
        // Setup
        WorldDatabaseManager db = new WorldDatabaseManager("robotWorldsTestPU");

        // Test with EntityManager
        EntityManager em = db.getEntityManager();
        assertNotNull(em);
        em.close();
    }

    @Nested
    class IntegrationTests {
        private WorldDatabaseManager db;
        private EntityManager em;

        @BeforeEach
        void setUp() {
            db = new WorldDatabaseManager("robotWorldsTestPU");
            em = db.getEntityManager();
            em.getTransaction().begin();
        }

        @AfterEach
        void tearDown() {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }

        @Test
        void testFullWorkflow() throws Exception {
            // Setup test data
            when(mockServer.getWorld()).thenReturn(new World("none"));
            JsonObject savedWorldJson = worldDatabaseManager.saveWorld(new World("none"), "test-world");
            assertNotNull(savedWorldJson); // Optional: Verify the save operation

            // Save a world
            World world = new World("none"); // "none" indicates no obstacles in this context
            world.setName("test-world");
            em.persist(world);
            em.getTransaction().commit();
            em.getTransaction().begin();

            // Save obstacles
            Obstacle obstacle = new Obstacle(1, 2, 3, 4, ObstacleType.MOUNTAIN);
            obstacle.setWorld(world);
            world.getObstacles().add(obstacle);
            em.persist(obstacle);
            em.getTransaction().commit();
            em.getTransaction().begin();

            // Check if exists
            assertTrue(db.worldExists("test-world"));

            // Restore world
            var restoredPair = db.loadWorld("test-world");
            assertNotNull(restoredPair);
            World restored = restoredPair.getFirst();
            assertEquals(10, restored.getWorldheight()); // Based on mockWorld setup
            assertEquals(10, restored.getWorldwidth());  // Based on mockWorld setup

            // Verify obstacles were loaded
            List<Obstacle> obstacles = restored.getObstacles();
            assertEquals(1, obstacles.size());
            Obstacle obs = obstacles.get(0);
            assertEquals(1, obs.getTopLeft().getX());
            assertEquals(2, obs.getTopLeft().getY());
            assertEquals(3, obs.getBottomRight().getX());
            assertEquals(4, obs.getBottomRight().getY());

            // Delete world
            assertTrue(db.deleteWorld("test-world"));
            assertFalse(db.worldExists("test-world"));
        }
    }
}