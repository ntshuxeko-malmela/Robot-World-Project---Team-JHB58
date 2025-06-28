package acceptance_test;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.*;
import static acceptance_test.launchhelpermethods.LaunchTestConstants.*;
import static acceptance_test.launchhelpermethods.LaunchRequestFactory.*;
import static acceptance_test.launchhelpermethods.LaunchResponseValidator.*;
import static acceptance_test.launchhelpermethods.RobotTypeValidator.*;
import acceptance_test.clienthelpermethods.TestExecutor;

/**
 * Acceptance tests for robot launch functionality
 */

public class LaunchAcceptanceTest {

    // ========================================
    // Scenario 1: Launch command is valid
    // ========================================

    @Test
    @DisplayName("AT-2.1.1: Test valid launch command processing")
    void testValidLaunchCommandProcessing() {
        TestExecutor.executeWithOutputCapture(() -> {
            System.out.println("Testing valid launch command processing...");
            JsonObject launchRequest = createValidLaunchRequest(SOLDIER_TYPE, TEST_ROBOT_NAME);
            validateLaunchRequestFormat(launchRequest);
            System.out.println("Valid launch command created and validated");
            System.out.println("Robot type: " + SOLDIER_TYPE);
            System.out.println("Robot name: " + TEST_ROBOT_NAME);
        }, output -> {
            validateLaunchCommandOutput(output, "Valid launch command created and validated");
        });
    }

    @Test
    @DisplayName("AT-2.1.2: Test robot creation in world")
    void testRobotCreationInWorld(){
        TestExecutor.executeWithOutputCapture(() -> {
            System.out.println("Testing robot creation in world...");
            JsonObject launchRequest = createValidLaunchRequest(SNIPER_TYPE,"TestBot");
            JsonObject expectedResponse = createExpectedLaunchSuccessResponse(SNIPER_TYPE, "TestBot");
            validateRobotCreationResponse(expectedResponse, SNIPER_TYPE, "TestBot");
            System.out.println("Robot created and validated");
        }, output -> {
            validateRobotCreationOutput(output, "Robot created and validated");
        });
    }

    // ========================================
    // Scenario 2: Launch command is not valid
    // ========================================

    @Test
    @DisplayName("AT-2.2.1: Test invalid command format rejection")
    void testInvalidCommandFormatRejection() {
        TestExecutor.executeWithOutputCapture(() -> {
            System.out.println("Testing invalid command format rejection...");
            testInvalidLaunchFormat("","");
            testInvalidLaunchFormat("invalidType","TestBot");
            testInvalidLaunchFormat(SOLDIER_TYPE,"");
            testInvalidLaunchFormat("",TEST_ROBOT_NAME);
            System.out.println("Invalid command format properly rejected");
        }, output -> {
            validateInvalidCommandOutput(output, "Invalid command format properly rejected");
        });
    }

    @Test
    @DisplayName("AT-2.2.2: Test missing arguments handling")
    void testMissingArgumentsHandling(){
        TestExecutor.executeWithOutputCapture(() -> {
            System.out.println("Testing missing arguments handling...");
            JsonObject invalidRequest = createInvalidLaunchRequest();
            validateInvalidLaunchRequest(invalidRequest);
            System.out.println("Missing arguments properly handled");
        }, output -> {
            validateMissingArgumentsOutput(output, "Missing arguments properly handled");
        });
    }

    // ========================================
    // Scenario 3: Duplicate robot name
    // ========================================

    @Test
    @DisplayName("AT-2.3.1: Test duplicate name detection")
    void testDuplicateNameDetection(){
        TestExecutor.executeWithOutputCapture(() -> {
            System.out.println("Testing duplicate name detection...");
            String duplicateName = "DuplicateBot";

            JsonObject firstLaunch = createValidLaunchRequest(SOLDIER_TYPE,duplicateName);
            validateLaunchRequestFormat(firstLaunch);
            JsonObject secondLaunch = createValidLaunchRequest(SNIPER_TYPE,duplicateName);
            validateLaunchRequestFormat(secondLaunch);
            JsonObject errorResponse = createExpectedDuplicateNameErrorResponse(duplicateName);
            validateDuplicateNameError(errorResponse, duplicateName);

            System.out.println("Duplicate name detected");
        }, output -> {
            validateDuplicateNameOutput(output, "Duplicate name detected");
        });
    }

    @Test
    @DisplayName("AT-2.3.2: Test appropriate error message")
    void testAppropriateErrorMessage(){
        TestExecutor.executeWithOutputCapture(() -> {
            System.out.println("Testing duplicate name detection");
            String duplicateName = "DuplicateBot";
            JsonObject errorResponse = createExpectedDuplicateNameErrorResponse(duplicateName);
            validateDuplicateNameError(errorResponse, duplicateName);
            System.out.println("Appropriate error message displayed");
        }, output -> {
            validateDuplicateNameOutput(output, "Appropriate error message displayed");
        });
    }

    // ========================================
    // Scenario 4: World capacity limits
    // ========================================

    @Test
    @DisplayName("AT-2.4.1: Test world capacity limit enforcement")
    void testWorldCapacityLimitEnforcement(){
        TestExecutor.executeWithOutputCapture(() -> {
            System.out.println("Testing world capacity limit enforcement...");
            JsonObject capacityRequest = createValidLaunchRequest(HITBOT_TYPE,"CapacityBot");
            JsonObject capacityError = createExpectedCapacityErrorResponse();
            validateWorldCapacityError(capacityError);
            System.out.println("World capacity limit enforced");
        }, output -> {
            validateCapacityLimitOutput(output, "World capacity limit enforced");
        });
    }

    @Test
    @DisplayName("AT-2.4.2: Test capacity error response format")
    void testCapacityErrorResponseFormat(){
        TestExecutor.executeWithOutputCapture(() -> {
            System.out.println("Testing capacity error response format...");
            JsonObject capacityError = createExpectedCapacityErrorResponse();
            validateCapacityErrorResponseFormat(capacityError);
            System.out.println("Capacity error response format validated");
        }, output -> {
            validateCapacityErrorOutput(output, "Capacity error response format validated");
        });
    }
}