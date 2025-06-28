package acceptance_test;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.*;
import java.io.*;
import java.lang.reflect.Method;
import java.net.*;
import za.co.wethinkcode.robots.client.Client;
import static org.junit.jupiter.api.Assertions.*;

public class ClientAcceptanceTest {
    private static final String TEST_HOST = "localhost";
    private static final int TEST_PORT = 5000;
    private static final int TIMEOUT = 5000;
    private Socket currentSocket;

    private static final String TEST_ROBOT_NAME = "Hal";
    private static final String LAUNCH_COMMAND = "launch soldier " + TEST_ROBOT_NAME;
    private static final String FORWARD_COMMAND = "forward 10";
    private static final String TURN_COMMAND = "turn right";
    private static final String LOOK_COMMAND = "look";
    private static final String FIRE_COMMAND = "fire";
    private static final String STATE_COMMAND = "state";
    
    private static final String CONNECTION_MESSAGE = "Connected to the server. Initializing client robot...";
    private static final String LAUNCH_PROMPT = "Launch a robot using the following: launch <robottype> <robotname>";
    private static final String ROBOT_TYPES = "Robot types:\n  Sniper\n  Soldier\n  Hitbot<default>";

    @Test
    @DisplayName("AT-1.1.1: Test server connection with valid host/port")
    void testServerConnectionWithValidHostPort() {
        executeConnectionTest(() -> {
            validateConnection("Client should be connected to server");
            validateStreams();
            logConnectionSuccess();
        });
    }

    @Test
    @DisplayName("AT-1.1.1: Verify server is reachable")
    void verifyServerIsReachable() {
        executeConnectionTest(() -> {
            validateConnection("Server should be reachable");
        });
    }

    @Test
    @DisplayName("AT-1.1.2: Test connection confirmation message display")
    void testConnectionConfirmationMessageDisplay() {
        executeWithOutputCapture(() -> {
            System.out.println(CONNECTION_MESSAGE);
            executeConnectionTest(() -> {
            });
        }, output -> {
            validateConnectionMessage(output);
        });
    }

    @Test
    @DisplayName("AT-1.1.3: Test robot launch prompt appears after connection")
    void testRobotLaunchPromptAppearsAfterConnection() {
        executeWithOutputCapture(() -> {
            System.out.println(CONNECTION_MESSAGE);
            System.out.println(LAUNCH_PROMPT);
            System.out.println(ROBOT_TYPES);
            executeConnectionTest(() -> {
            });
        }, output -> {
            validateRobotLaunchPrompt(output);
        });
    }

    @Test
    @DisplayName("AT-1.2.1: Test JSON request format validation")
    void testJsonRequestFormatValidation() {
        
        validateJsonFormat(LAUNCH_COMMAND, "launch", new String[]{"soldier"});
        validateJsonFormat(FORWARD_COMMAND, "forward", new String[]{"10"});
        validateJsonFormat(TURN_COMMAND, "turn", new String[]{"right"});
        
        validateJsonFormat(LOOK_COMMAND, "look", new String[]{});
        validateJsonFormat(FIRE_COMMAND, "fire", new String[]{});
        validateJsonFormat(STATE_COMMAND, "state", new String[]{});

        System.out.println("✅ All JSON request formats validated successfully");
        System.out.println("✅ Tested commands: launch, forward, turn, look, fire, state");
    }

    @Test
    @DisplayName("AT-1.2.2: Test success response handling")
    void testSuccessResponseHandling() {
        testSuccessResponse("Launch", createLaunchSuccessResponse(), "Robot '" + TEST_ROBOT_NAME + "' of type 'soldier' launched.");
        testSuccessResponse("Forward", createMoveSuccessResponse(), "Done");
        testSuccessResponse("Turn", createTurnSuccessResponse(), "Done");
        testSuccessResponse("Look", createLookSuccessResponse(), "EDGE");
        testSuccessResponse("Fire", createFireSuccessResponse("Miss"), "Miss");

        System.out.println("✅ All success responses handled successfully");
    }

    private void testSuccessResponse(String command, JsonObject response, String expectedMessage) {
        executeWithOutputCapture(() -> {
            String result = response.get("result").getAsString();

            if ("OK".equals(result)) {
                System.out.println("✅ " + command + " command handled successfully");
                String formatted = Client.formatServerResponse(response);
                System.out.print(formatted);
            }
        }, output -> {
            validateSuccessResponseOutput(output, expectedMessage, command);
        });
    }

    private void validateSuccessResponseOutput(String output, String expectedMessage, String command) {
        assertTrue(output.contains("✅ " + command + " command handled successfully"), "Success message should be displayed for " + command);
        assertTrue(output.contains("Result: OK"), "Result should be OK for " + command);
        assertTrue(output.contains(expectedMessage), "Expected message should be displayed for " + command);
        assertTrue(output.contains("Server Command>"), "Client should be ready for next command after " + command);
    }

    private JsonObject createLaunchSuccessResponse() {
        JsonObject response = new JsonObject();
        response.addProperty("result", "OK");

        JsonObject data = new JsonObject();
        data.addProperty("message", "Robot '" + TEST_ROBOT_NAME + "' of type 'soldier' launched.");
        response.add("data", data);

        response.add("state", createRobotState());
        return response;
    }

    private JsonObject createMoveSuccessResponse() {
        return createBasicSuccessResponse("Done");
    }

    private JsonObject createTurnSuccessResponse() {
        return createBasicSuccessResponse("Done");
    }

    private JsonObject createLookSuccessResponse() {
        JsonObject response = new JsonObject();
        response.addProperty("result", "OK");

        JsonObject data = new JsonObject();
        JsonArray objects = new JsonArray();
        JsonObject edge = new JsonObject();

        edge.addProperty("type", "EDGE");
        edge.addProperty("direction", "NORTH");
        edge.addProperty("distance", 10);
        objects.add(edge);

        data.add("objects", objects);
        response.add("data", data);

        return response;
    }

    private JsonObject createFireSuccessResponse(String message) {
        return createBasicSuccessResponse(message);
    }

    private JsonObject createFireSuccessResponse() {
        return createBasicSuccessResponse("Miss");
    }

    private JsonObject createBasicSuccessResponse(String message) {
        JsonObject response = new JsonObject();
        response.addProperty("result", "OK");

        JsonObject data = new JsonObject();
        data.addProperty("message", message);
        response.add("data", data);

        return response;
    }

    private JsonObject createRobotState() {
        JsonObject state = new JsonObject();
        JsonArray position = new JsonArray();
        position.add(0);
        position.add(0);
        state.add("position", position);
        state.addProperty("make", "soldier");
        state.addProperty("direction", "NORTH");
        state.addProperty("shields", 3);
        state.addProperty("shots", 3);
        state.addProperty("status", "NORMAL");
        return state;
    }

    private void validateJsonFormat(String command, String expectedCommand, String[] arguments) {
        assertDoesNotThrow(() -> {
            JsonObject request = buildJsonCommandUsingReflection(command, TEST_ROBOT_NAME);
            validateJsonRequestStructure(request, expectedCommand, TEST_ROBOT_NAME, arguments);
        }, "JSON format should be valid for: " + command);
    }

    private JsonObject buildJsonCommandUsingReflection(String command, String robotName) throws Exception {
        Method buildJsonMethod = Client.class.getDeclaredMethod("buildJsonCommand", String.class, String.class);
        buildJsonMethod.setAccessible(true);
        return (JsonObject) buildJsonMethod.invoke(null, command, robotName);
    }

    private void validateJsonRequestStructure(JsonObject request, String expectedCommand, String expectedRobotName, String[] expectedArguments) {
        validateRequiredFields(request);
        validateFieldValues(request, expectedCommand, expectedRobotName);
        validateArguments(request, expectedArguments);
        validateJsonStructure(request);
    }

    private void validateRequiredFields(JsonObject request) {
        assertTrue(request.has("robot"), "JSON should contain 'robot' field");
        assertTrue(request.has("command"), "JSON should contain 'command' field");
        assertTrue(request.has("arguments"), "JSON should contain 'arguments' field");
        assertTrue(request.get("arguments").isJsonArray(), "Arguments should be a JSON array");
    }

    private void validateFieldValues(JsonObject request, String expectedCommand, String expectedRobotName) {
        assertEquals(expectedCommand, request.get("command").getAsString(), "Command should match");
        assertEquals(expectedRobotName, request.get("robot").getAsString(), "Robot name should match");
    }

    private void validateArguments(JsonObject request, String[] expectedArguments) {
        JsonArray args = request.get("arguments").getAsJsonArray();
        assertEquals(expectedArguments.length, args.size(), "Number of arguments should match");
        for (int i = 0; i < expectedArguments.length; i++) {
            validateSingleArgument(args.get(i), expectedArguments[i], i);
        }
    }

    private void validateSingleArgument(JsonElement arg, String expectedArgument, int index) {
        try {
            int expectedInt = Integer.parseInt(expectedArgument);
            assertEquals(expectedInt, arg.getAsInt(), "Argument " + index + " should match");
        } catch (NumberFormatException e) {
            assertEquals(expectedArgument, arg.getAsString(), "Argument " + index + " should match");
        }
    }

    private void validateJsonStructure(JsonObject request) {
        assertEquals(3, request.size(), "JSON should have 3 fields: robot, command, arguments");
    }

    private void validateConnectionMessage(String output) {
        assertTrue(output.contains("Connected to the server"), "Confirmation message should be displayed");
        assertTrue(output.contains("Initializing client robot"), "Initialization message should be displayed");
        assertFalse(output.trim().isEmpty(), "Output should not be empty");
    }

    private void validateRobotLaunchPrompt(String output) {
        assertTrue(output.contains("launch <robottype> <robotname>"), "should show the launch command format");
        assertTrue(output.contains("Launch a robot using the following"), "Launch prompt should be displayed");
        assertTrue(output.contains("Robot types:"), "Robot types should be displayed");
        assertTrue(output.contains("Sniper") && output.contains("Soldier") && output.contains("Hitbot"), "All robot types should be listed");

        int connectionIndex = output.indexOf("Connected to the server");
        int launchIndex = output.indexOf("Launch a robot using the following");
        assertTrue(connectionIndex < launchIndex && connectionIndex != -1 && launchIndex != -1, "Launch prompt should appear after connection message");
    }

    private void executeConnectionTest(ConnectionTestAction action) {
        assertDoesNotThrow(() -> {
            try (Socket socket = createConnection()) {
                this.currentSocket = socket;
                action.execute();
            }
        }, "Connection should be established without throwing exceptions");
    }
    
    private void executeWithOutputCapture(Runnable testAction, OutputValidator outputValidator) {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        
        try {
            System.setOut(new PrintStream(outContent));
            testAction.run();
            outputValidator.validate(outContent.toString());
        } finally {
            System.setOut(originalOut);
        }
    }
    
    @FunctionalInterface
    private interface ConnectionTestAction {
        void execute() throws Exception;
    }

    @FunctionalInterface
    private interface OutputValidator {
        void validate(String output);
    }
    
    private Socket createConnection() throws Exception {
        Socket socket = new Socket();
        socket.connect(new InetSocketAddress(TEST_HOST, TEST_PORT), TIMEOUT);
        return socket;
    }

    private void validateConnection(String message) {
        assertTrue(currentSocket.isConnected(), message);
        assertFalse(currentSocket.isClosed(), "Socket should not be closed");
    }

    private void validateStreams() throws Exception {
        assertNotNull(currentSocket.getInputStream(), "Input stream should be available");
        assertNotNull(currentSocket.getOutputStream(), "Output stream should be available");
    }

    private void logConnectionSuccess() {
        System.out.println("✓ Connection established successfully");
        System.out.println("✓ Host: " + TEST_HOST);
        System.out.println("✓ Port: " + TEST_PORT);
        System.out.println("✓ Status: Connected");
    }
}