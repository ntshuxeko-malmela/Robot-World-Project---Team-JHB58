package za.co.wethinkcode.robots.presentation.api;

import com.google.gson.JsonObject;
import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import org.junit.jupiter.api.*;
import za.co.wethinkcode.robots.infrastructure.persistence.WorldDatabaseManager;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ApiServerTest {

    private ApiServer server;
    private final int port = 5051; // test port
    private WorldDatabaseManager worldDb;

    @BeforeAll
    void startServer() {
        server = new ApiServer("robotWorldsTestPU"); // pass persistence unit
        server.start(port);
        worldDb = server.getWorldDb(); // use server's DB instance
    }

    @AfterAll
    void stopServer() {
        server.stop();
    }

    @Test
    void testGetCurrentWorld() throws Exception {
        HttpResponse<JsonNode> response = Unirest.get("http://localhost:" + port + "/world")
                .asJson();

        assertEquals(200, response.getStatus());

        JsonObject worldJson = worldDb.getCurrentWorld();
        assertNotNull(worldJson);
        assertTrue(response.getBody().toString().contains(worldJson.get("name").getAsString()));
    }

    @Test
    void testGetWorldByName() throws Exception {
        String worldName = "DefaultWorld";
        HttpResponse<JsonNode> response = Unirest.get("http://localhost:" + port + "/world/" + worldName)
                .asJson();

        assertEquals(200, response.getStatus());

        JsonObject worldJson = worldDb.getWorldByName(worldName);
        assertNotNull(worldJson);
        assertTrue(response.getBody().toString().contains(worldName));
    }

    @Test
    void testLaunchRobot() throws Exception {
        JsonObject body = new JsonObject();
        body.addProperty("robotName", "TestBot");
        body.addProperty("robotType", "soldier");

        HttpResponse<JsonNode> response = Unirest.post("http://localhost:" + port + "/robot/launch") // correct endpoint
                .header("Content-Type", "application/json")
                .body(body.toString())
                .asJson();

        assertEquals(201, response.getStatus());
        String respBody = response.getBody().toString();
        assertTrue(respBody.contains("TestBot"));

        // Confirm robot exists in current world
        JsonObject worldJson = worldDb.getCurrentWorld();
        assertTrue(worldJson.getAsJsonArray("robots")
                .toString().contains("TestBot"));
    }

    @Test
    void testLaunchRobotNameTaken() throws Exception {
        // Attempt to launch a robot with the same name "TestBot"
        JsonObject body = new JsonObject();
        body.addProperty("robotName", "TestBot");
        body.addProperty("robotType", "soldier");

        HttpResponse<JsonNode> response = Unirest.post("http://localhost:" + port + "/robot/launch")
                .header("Content-Type", "application/json")
                .body(body.toString())
                .asJson();

        assertEquals(400, response.getStatus());
        assertTrue(response.getBody().toString().contains("Too many of you in this world"));
    }
}
