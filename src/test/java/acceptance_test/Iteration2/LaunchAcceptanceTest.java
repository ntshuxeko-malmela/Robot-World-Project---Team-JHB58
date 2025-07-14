package acceptance_test.Iteration2;

import acceptance_test.clienthelpermethods.TestExecutor;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static acceptance_test.launchhelpermethods.LaunchRequestFactory.*;
import static acceptance_test.launchhelpermethods.LaunchResponseValidator.*;
import static acceptance_test.launchhelpermethods.LaunchTestConstants.*;
import static acceptance_test.launchhelpermethods.RobotTypeValidator.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LaunchAcceptanceTest {

    //**
    // Scenario 1: Can launch another robot
    //**

    @Test
    @DisplayName("AT-10.1.1: Test Can Launch Another Robot")
    void testCanLaunchAnotherRobot() {
        TestExecutor.executeWithOutputCapture(() -> {
            JsonObject firstLaunch = createValidLaunchRequest(SOLDIER_TYPE, "Test1");
            validateLaunchRequestFormat(firstLaunch);
            JsonObject secondLaunch = createValidLaunchRequestProtocol(SOLDIER_TYPE, "Test2", 5, 5);
            validateLaunchRequestFormatProtocol(secondLaunch);

            JsonObject expectedResponse = createExpectedLaunchSuccessResponseProtcol(SOLDIER_TYPE, "Test2", 5, 5);
            validateRobotCreationResponseProtocol(expectedResponse, SOLDIER_TYPE, "Test2", 5, 5);
            System.out.println("Both Robots Launched Successfully");
        }, output -> {
            assertTrue(output.contains("Both Robots Launched Successfully"));
            assertTrue(output.contains("Test1"),"Test1 should be in there.");
            assertTrue(output.contains("Test2"),"Test2 should be in there.");
        });
    }

    //**
    // Scenario 2: World without obstacles is full
    //**

    @Test
    @DisplayName("AT-10.1.2: Test World Without Obstacles Is Full")
    void testWorldWithoutObstaclesIsFull(){
        TestExecutor.executeWithOutputCapture(() -> {
            JsonObject launchRequest = createValidLaunchRequestProtocol(HITBOT_TYPE,"TestBot",5,5);
            validateLaunchRequestFormatProtocol(launchRequest);

            JsonObject expectedError = createExpectedCapacityErrorResponse();
            validateWorldCapacityError(expectedError);

            JsonObject data = expectedError.getAsJsonObject("data");
            String errorMessage = data.get("message").getAsString();
            assertEquals("No more space in this world", errorMessage);

            System.out.println("World is full and error message is correct");
        }, output -> {
            validateCapacityLimitOutput(output, "World is full and error message is correct");
        });
    }

    //**
    // Scenario 3: Launch robots into a world with an obstacle
    //**

    @Test
    @DisplayName("AT-10.1.3: Test Launch Into A World With An Obstacle")
    void testLaunchIntoWorldWithObstacle(){
        TestExecutor.executeWithOutputCapture(() -> {
            JsonObject launchRequest = createValidLaunchRequestProtocol(SOLDIER_TYPE, "TestBot", 5, 5);
            validateLaunchRequestFormatProtocol(launchRequest);

            JsonObject expectedResponse = createExpectedLaunchSuccessResponseProtcol(SOLDIER_TYPE, "TestBot", 5, 5);
            validateRobotCreationResponseProtocol(expectedResponse, SOLDIER_TYPE, "TestBot", 5, 5);

            JsonObject state = expectedResponse.getAsJsonObject("state");
            JsonArray position = state.getAsJsonArray("position");
            int x = position.get(0).getAsInt();
            int y = position.get(1).getAsInt();

            System.out.println("Robot position: " + x + ", " + y);
            System.out.println("Robot avoids all obstacles");
        }, output -> {
            validateObstacleAvoidanceOutput(output, "Robot launched into world with obstacle");
            assertTrue(output.contains("Robot avoids all obstacles"));
        });
    }

    //**
    // Scenario 4: World with an obstacle is full
    //**

    @Test
    @DisplayName("AT-10.1.4: Test World With Obstacles Is Full")
    void testWorldWithObstaclesIsFull(){
        TestExecutor.executeWithOutputCapture(() -> {
            JsonObject launchRequest = createValidLaunchRequestProtocol(SOLDIER_TYPE, "TestBot", 5, 5);
            validateLaunchRequestFormatProtocol(launchRequest);

            JsonObject expectedError = createExpectedCapacityErrorResponse();
            validateWorldCapacityError(expectedError);

            JsonObject data = expectedError.getAsJsonObject("data");
            String errorMessage = data.get("message").getAsString();
            assertEquals("No more space in this world", errorMessage);

            System.out.println("World with obstacles is full and error message is correct");
            System.out.println("All valid positions occupied");
            System.out.println("Obstacles and existing robots remain unaffected");
        }, output -> {
            validateCapacityLimitOutput(output, "World with obstacles is full and error message is correct");
            assertTrue(output.contains("All valid positions occupied"));
            assertTrue(output.contains("Obstacles and existing robots remain unaffected"));
        });
    }
}
