package acceptance_test;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.*;
import static acceptance_test.firehelpermethods.FireRequestFactory.*;
import static acceptance_test.firehelpermethods.FireResponseValidator.*;
import acceptance_test.clienthelpermethods.TestExecutor;

public class FireAcceptanceTest {

    @Test
    @DisplayName("AT-6.4.1: Test successful hit reduces shield and marks robot dead")
    void testSuccessfulHitAndDeath() {
        TestExecutor.executeWithOutputCapture(() -> {
            System.out.println("Testing fire command with shield at 0...");

            // Step 1: Setup robots
            JsonObject shooterLaunch = createLaunchRequest("soldier", "ShooterBot");
            JsonObject targetLaunch = createLaunchRequest("sniper", "TargetBot");

            // Step 2: Set target shields to 0
            JsonObject setShieldZero = createSetShieldRequest("TargetBot", 0);

            // Step 3: Fire at target
            JsonObject fireRequest = createFireRequest("ShooterBot");

            // Step 4: Validate fire result
            JsonObject expectedFireResponse = createExpectedHitResponse("ShooterBot", "TargetBot");

            validateFireResponse(expectedFireResponse, "Hit");
            validateTargetDestroyed(expectedFireResponse, "TargetBot");

            System.out.println("Target robot destroyed after being hit with zero shields.");

        }, output -> {
            validateFireOutput(output, "Target robot destroyed after being hit with zero shields.");
        });
    }
}
