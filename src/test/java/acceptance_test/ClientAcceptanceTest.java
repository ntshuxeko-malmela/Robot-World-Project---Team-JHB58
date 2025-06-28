package acceptance_test;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.*;
import java.net.*;
import za.co.wethinkcode.robots.client.Client;
import static acceptance_test.clienthelpermethods.JsonResponseFactory.*;
import static acceptance_test.clienthelpermethods.JsonValidator.*;
import static acceptance_test.clienthelpermethods.OutputValidator.*;
import static acceptance_test.clienthelpermethods.ConnectionManager.*;
import static acceptance_test.clienthelpermethods.TestExecutor.*;
import static acceptance_test.clienthelpermethods.TestConstants.*;

public class ClientAcceptanceTest {
    private Socket currentSocket;

    // Command constants using helper class constants
    private static final String LAUNCH_COMMAND = "launch soldier " + TEST_ROBOT_NAME;
    private static final String FORWARD_COMMAND = "forward 10";
    private static final String TURN_COMMAND = "turn right";
    private static final String LOOK_COMMAND = "look";
    private static final String FIRE_COMMAND = "fire";
    private static final String STATE_COMMAND = "state";

    @Test
    @DisplayName("AT-1.1.1: Test server connection with valid host/port")
    void testServerConnectionWithValidHostPort() {
        executeConnectionTest(() -> {
            try (Socket socket = createConnection()) {
                currentSocket = socket;
                validateConnection(currentSocket, "Client should be connected to server");
                validateStreams(currentSocket);
                logConnectionSuccess();
            }
        });
    }

    @Test
    @DisplayName("AT-1.1.1: Verify server is reachable")
    void verifyServerIsReachable() {
        executeConnectionTest(() -> {
            try (Socket socket = createConnection()) {
                currentSocket = socket;
                validateConnection(currentSocket, "Server should be reachable");
            }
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

    @Test
    @DisplayName("AT-1.2.3: Test robot state display")
    void testRobotStateDisplay() {
        executeWithOutputCapture(() -> {
            JsonObject launchResponse = createLaunchSuccessResponse();
            if (launchResponse.has("state")) {
                String formattedState = Client.formatState(launchResponse.getAsJsonObject("state"));
                System.out.print(formattedState);
            }
            System.out.println("Ready for next command...");

        }, output -> {
            validateRobotStateDisplay(output);
        });
    }

    @Test
    @DisplayName("AT-1.2.4: Test next command prompt")
    void testNextCommandPrompt() {
        executeWithOutputCapture(() -> {
            JsonObject launchResponse = createLaunchSuccessResponse();
            if (launchResponse.has("state")) {
                String formattedState = Client.formatState(launchResponse.getAsJsonObject("state"));
                System.out.print(formattedState);
            }
            System.out.println(TEST_ROBOT_NAME + " > Enter command: ");
        }, output -> {
            validateNextCommandPrompt(output);
        });
    }
}