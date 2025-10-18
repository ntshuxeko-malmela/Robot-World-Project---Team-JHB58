package acceptance_test.data;

import org.junit.jupiter.api.*;
import za.co.wethinkcode.robots.domain.model.OperationalStatus;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.infrastructure.persistence.WorldDatabaseManager;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.domain.model.Direction;

import jakarta.persistence.EntityManager;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class WorldPersistenceAcceptanceTest {

    private WorldDatabaseManager dbManager;
    private final String TEST_DB_FILE = "robotWorldsTestPU";
    private World world;

    @BeforeAll
    void init() {
        dbManager = new WorldDatabaseManager(TEST_DB_FILE);
    }

    @BeforeEach
    void setUp() throws Exception {
        try (EntityManager em = dbManager.getEntityManager()) {
            em.getTransaction().begin();
            em.createQuery("DELETE FROM Obstacle").executeUpdate();
            em.createQuery("DELETE FROM Robot").executeUpdate();
            em.createQuery("DELETE FROM World").executeUpdate();
            em.getTransaction().commit();
        }
    }

    @AfterAll
    void tearDown() throws Exception {
        if (dbManager != null) dbManager.close();
    }

    private int getPersistedWorldId(String worldName) {
        try (EntityManager em = dbManager.getEntityManager()) {
            em.getTransaction().begin();
            World persisted = em.createQuery("SELECT w FROM World w WHERE w.name = :name", World.class)
                    .setParameter("name", worldName)
                    .getSingleResult();
            em.getTransaction().commit();
            return persisted.getId();
        }
    }

    @Test
    @Order(1)
    @DisplayName("AT-DB-01: Save world and verify obstacle count")
    void testSaveWorldWithMazeObstacles() throws Exception {
        world = new World(false); // maze obstacles exist
        dbManager.saveWorld(world, "EmptyWorld");

        int worldId = getPersistedWorldId("EmptyWorld");

        try (EntityManager em = dbManager.getEntityManager()) {
            long robotCount = (long) em.createQuery("SELECT COUNT(r) FROM Robot r WHERE r.world.id = :id")
                    .setParameter("id", worldId).getSingleResult();
            long obstacleCount = (long) em.createQuery("SELECT COUNT(o) FROM Obstacle o WHERE o.world.id = :id")
                    .setParameter("id", worldId).getSingleResult();

            assertEquals(0, robotCount, "No robots should be saved");
            assertEquals(world.getObstacles().size(), obstacleCount,
                    "Maze obstacles should be saved");
        }
    }

    @Test
    @Order(2)
    @DisplayName("AT-DB-02: Save 1 robot and 1 obstacle")
    void testSaveOneRobotOneObstacle() throws Exception {
        world = new World(false);

        // Add a single robot
        Robot r1 = new Robot("HAL", "hitbot");
        r1.setPosition(new Position(0, 0));
        world.addRobot(r1);

        // Add a single obstacle
        Obstacle o1 = new Obstacle(1, 1, 1, 1, ObstacleType.MOUNTAIN);
        o1.setWorld(world);
        world.getObstacleList().add(o1);

        dbManager.saveWorld(world, "TestWorld");
        int worldId = getPersistedWorldId("TestWorld");

        try (EntityManager em = dbManager.getEntityManager()) {
            long robotCount = (long) em.createQuery("SELECT COUNT(r) FROM Robot r WHERE r.world.id = :id")
                    .setParameter("id", worldId)
                    .getSingleResult();

            // Filter for the obstacle we added
            Obstacle savedObstacle = em.createQuery(
                            "SELECT o FROM Obstacle o WHERE o.world.id = :id AND o.topLeftX = :x AND o.topLeftY = :y", Obstacle.class)
                    .setParameter("id", worldId)
                    .setParameter("x", 1)
                    .setParameter("y", 1)
                    .getSingleResult();

            assertEquals(1, robotCount, "One robot should be saved");
            assertNotNull(savedObstacle, "The added obstacle should be saved");
            assertEquals(ObstacleType.MOUNTAIN, savedObstacle.getType());
        }
    }



    @Test
    @Order(3)
    @DisplayName("AT-DB-03: Save and load world state")
    void testSaveAndLoadWorld() throws Exception {
        world = new World(false);

        Robot r1 = new Robot("HAL", "hitbot");
        r1.setPosition(new Position(2, 2));
        world.addRobot(r1);

        Obstacle o1 = new Obstacle(5, 5, 4, 4, ObstacleType.LAKE);
        o1.setWorld(world);
        world.getObstacleList().add(o1);

        dbManager.saveWorld(world, "LoadedWorld");

        var loadedPair = dbManager.loadWorld("LoadedWorld");
        assertNotNull(loadedPair, "Loaded world should not be null");

        World loadedWorld = loadedPair.getFirst();
        assertEquals(1, loadedWorld.getRobots().size(), "Should load one robot");
        assertEquals(world.getObstacles().size(), loadedWorld.getObstacleList().size(),
                "Maze + added obstacles should load");

        Robot loadedRobot = loadedWorld.getRobots().get(0);
        assertEquals("HAL", loadedRobot.getName());
        assertEquals(new Position(2, 2), loadedRobot.getPosition());

        Obstacle loadedObstacle = loadedWorld.getObstacleList().stream()
                .filter(o -> o.getType() == ObstacleType.LAKE).findFirst().orElse(null);
        assertNotNull(loadedObstacle, "Added obstacle should be loaded");
    }

    @Test
    @Order(4)
    @DisplayName("AT-DB-04: Save DEAD robot")
    void testSaveDeadRobot() throws Exception {
        world = new World(false);

        Robot r1 = new Robot("RIPBOT", "hitbot");
        r1.setPosition(new Position(5, 5));
        r1.setStatus(OperationalStatus.DEAD);
        world.addRobot(r1);

        dbManager.saveWorld(world, "DeadWorld");
        int worldId = getPersistedWorldId("DeadWorld");

        try (EntityManager em = dbManager.getEntityManager()) {
            Robot savedRobot = em.createQuery("SELECT r FROM Robot r WHERE r.world.id = :id", Robot.class)
                    .setParameter("id", worldId).getSingleResult();
            assertEquals(OperationalStatus.DEAD, savedRobot.getStatus(), "Robot status should be DEAD");
        }
    }

    @Test
    @Order(5)
    @DisplayName("AT-DB-06: Save multiple robots and obstacles")
    void testSaveMultipleRobotsAndObstacles() throws Exception {
        world = new World(false);

        for (int i = 0; i < 3; i++) {
            Robot r = new Robot("Bot" + i, "hitbot");
            r.setPosition(new Position(i, i));
            world.addRobot(r);
        }

        Obstacle o1 = new Obstacle(0, 1, 0, 1, ObstacleType.MOUNTAIN);
        Obstacle o2 = new Obstacle(2, 2, 2, 2, ObstacleType.LAKE);
        o1.setWorld(world);
        o2.setWorld(world);
        world.getObstacleList().add(o1);
        world.getObstacleList().add(o2);

        dbManager.saveWorld(world, "BulkWorld");
        int worldId = getPersistedWorldId("BulkWorld");

        try (EntityManager em = dbManager.getEntityManager()) {
            long robotCount = (long) em.createQuery("SELECT COUNT(r) FROM Robot r WHERE r.world.id = :id")
                    .setParameter("id", worldId).getSingleResult();
            long obstacleCount = (long) em.createQuery("SELECT COUNT(o) FROM Obstacle o WHERE o.world.id = :id")
                    .setParameter("id", worldId).getSingleResult();

            assertEquals(3, robotCount, "Three robots should be saved");
            assertEquals(world.getObstacles().size(), obstacleCount,
                    "Maze + added obstacles should be saved");
        }
    }

    @Test
    @Order(6)
    @DisplayName("AT-DB-07: Load saved world with correct data")
    void testLoadSavedWorld() throws Exception {
        world = new World(false);

        Robot hal = new Robot("HAL", "hitbot");
        hal.setPosition(new Position(0, 0));
        world.addRobot(hal);

        Obstacle o1 = new Obstacle(1, 1, 1, 1, ObstacleType.MOUNTAIN);
        o1.setWorld(world);
        world.getObstacleList().add(o1);

        dbManager.saveWorld(world, "RestorationTestWorld");
        int worldId = getPersistedWorldId("RestorationTestWorld");

        try (EntityManager em = dbManager.getEntityManager()) {
            World savedWorld = em.find(World.class, worldId);
            assertNotNull(savedWorld);
            assertEquals("RestorationTestWorld", savedWorld.getName());

            List<Robot> robots = em.createQuery("SELECT r FROM Robot r WHERE r.world.id = :id", Robot.class)
                    .setParameter("id", worldId).getResultList();
            assertEquals(1, robots.size());
            assertEquals("HAL", robots.get(0).getName());

            List<Obstacle> obstacles = em.createQuery("SELECT o FROM Obstacle o WHERE o.world.id = :id", Obstacle.class)
                    .setParameter("id", worldId).getResultList();
            assertEquals(world.getObstacles().size(), obstacles.size(),
                    "Maze + added obstacles should be loaded");
        }
    }
}
