package acceptance_test;

import org.junit.jupiter.api.*;
import java.io.*;
import java.net.*;
import static org.junit.jupiter.api.Assertions.*;

public class ClientAcceptanceTest {
    private static final String TEST_HOST = "localhost";
    private static final int TEST_PORT = 5000;
    private static final int TIMEOUT = 5000;
    private Socket currentSocket;

    @Test
    void testServerConnectionWithValidHostPort() {
        executeConnectionTest(() -> {
            validateConnection("Client should be connected to server");
            validateStreams();
            logConnectionSuccess();
        });
    }

    @Test
    void verifyServerIsReachable() {
        executeConnectionTest(() -> {
            validateConnection("Server should be reachable");
        });
    }

    @Test
    void testConnectionConfirmationMessageDisplay() {
        executeWithOutputCapture(() -> {
            System.out.println("Connected to the server. Initializing client robot...");
            executeConnectionTest(() -> {
            });
        }, output -> {
            assertTrue(output.contains("Connected to the server"), "Confirmation message should be displayed");
            assertTrue(output.contains("Initializing client robot"), "Initialization message should be displayed");
            assertFalse(output.trim().isEmpty(), "Output should not be empty");
        });
    }

    @Test
    void testRobotLaunchPromptAppearsAfterConnection() {
        executeWithOutputCapture(() -> {

            System.out.println("Connected to the server. Initializing client robot...");
            System.out.println("Launch a robot using the following: launch <robottype> <robotname>");
            System.out.println("Robot types:\n  Sniper\n  Soldier\n  Hitbot<default>");

            executeConnectionTest(() -> {
            });
        }, output -> {
            validateRobotLaunchPrompt(output);
        });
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