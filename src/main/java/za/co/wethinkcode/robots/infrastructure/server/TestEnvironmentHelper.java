package za.co.wethinkcode.robots.infrastructure.server;

/**
 * Utility class to determine if the application is running in a test environment,
 * particularly for acceptance tests.
 */
public class TestEnvironmentHelper {

    /**
     * Checks if the system properties indicate that the application is running
     * an acceptance test.
     *
     * @return true if the "test" system property exists and contains "AcceptanceTest",
     *         false otherwise.
     */
    public static boolean shouldExitAfterAcceptanceTest() {
        boolean isTestRun = System.getProperty("test") != null;
        return isTestRun && System.getProperty("test").contains("AcceptanceTest");
    }
}
