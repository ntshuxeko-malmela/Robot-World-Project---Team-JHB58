package acceptance_test;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses({
        acceptance_test.ClientAcceptanceTest.class,
        acceptance_test.LaunchAcceptanceTest.class,
        acceptance_test.LaunchRobotAcceptanceTest.class,
        acceptance_test.LookAcceptanceTest.class,
        acceptance_test.look.LookAcceptanceTest.class,
        acceptance_test.look.LookDetectObstacleTest.class,
        acceptance_test.look.LookDetectRobotsAndObstacleTest.class,
        acceptance_test.Moveforward.MoveForwardAcceptanceTest.class,
        acceptance_test.Moveforward.MoveForwardEdgeAcceptanceTest.class,
        acceptance_test.robotState.RobotStateAcceptanceTest.class,
        acceptance_test.robotState.RobotStateNonExistentAcceptanceTest.class,
//        acceptance_test.WorldGui.WindowCreationTest.class,
        acceptance_test.WorldTests.WorldInitializationAcceptanceTest.class,
        acceptance_test.WorldTests.WorldPositionValidationAcceptanceTest.class,
        acceptance_test.WorldTests.WorldRobotAdditionAcceptanceTest.class,
        acceptance_test.WorldTests.WorldRobotDeathPitAcceptanceTest.class
})
public class AllAcceptanceTestSuite {
}

