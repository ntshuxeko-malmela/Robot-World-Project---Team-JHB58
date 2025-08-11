package za.co.wethinkcode.robots.presentation.server;

public class ServerPromptHelper {
    
    public static void printPrompt(boolean isUnitTestMode) {
        if (!isUnitTestMode) {
            System.out.print("\nServer Command> ");
        }
    }
}
