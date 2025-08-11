package za.co.wethinkcode.robots.infrastructure.server;

public class TestEnvironmentHelper {
    
    public static boolean shouldExitAfterAcceptanceTest() {
        boolean isTestRun = System.getProperty("test") != null;
        return isTestRun && System.getProperty("test").contains("AcceptanceTest");
    }
}
