package acceptance_test;

import org.junit.jupiter.api.*;
import java.net.*;
import static org.junit.jupiter.api.Assertions.*;

public class ClientAcceptanceTest {
    private static final String TEST_HOST = "localhost";
    private static final int TEST_PORT = 5000;
    private static final int TIMEOUT = 5000;

    @Test
    void testServerConnectionWithValidHostPort(){
            assertDoesNotThrow(() ->{
                try (Socket clientSocket = createConnection()) {
                    validateConnection(clientSocket, "Client should be connected to server");
                    validateStreams(clientSocket);
                    logConnectionSuccess();
                }
            }, "Connection should be established without throwing exceptions");
        }

    @Test
    void verifyServerIsReachable() {
        assertDoesNotThrow(() -> {
            try (Socket socket = createConnection()) {
                validateConnection(socket, "Server should be reachable");
            }
        }, "Server should be reachable.");
    }

    private Socket createConnection() throws Exception{
        Socket socket =new Socket();
        socket.connect(new InetSocketAddress(TEST_HOST, TEST_PORT), TIMEOUT);
        return socket;
    }

    private void validateConnection(Socket socket, String message) {
        assertTrue(socket.isConnected(), message);
        assertFalse(socket.isClosed(), "Socket should not be closed");
    }

    private void validateStreams(Socket socket) throws Exception{
        assertNotNull(socket.getInputStream(), "Input stream should be available");
        assertNotNull(socket.getOutputStream(), "Output stream should be available");
    }

    private void logConnectionSuccess() {
        System.out.println("✓ Connection established successfully");
        System.out.println("✓ Host: " + TEST_HOST);
        System.out.println("✓ Port: " + TEST_PORT);
        System.out.println("✓ Status: Connected");
    }
}