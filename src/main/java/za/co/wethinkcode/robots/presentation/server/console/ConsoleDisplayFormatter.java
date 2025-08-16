package za.co.wethinkcode.robots.presentation.server.console;

public class ConsoleDisplayFormatter {

    /**
     * Formats a success message for console output.
     * @param message The success message.
     * @return The formatted string.
     */
    public static String formatSuccess(String message) {
        return "[SUCCESS] " + message + "\n> ";
    }

    /**
     * Formats an error message for console output.
     * @param message The error message.
     * @return The formatted string.
     */
    public static String formatError(String message) {
        return "[ERROR] " + message + "\n> ";
    }
}