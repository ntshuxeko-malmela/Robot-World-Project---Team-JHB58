package za.co.wethinkcode.robots.domain.model;

public class CommandResult {
    private final boolean success;
    private final String message;
    private final OperationalStatus status;

    /**
     * Constructor for the CommandResult class.
     *
     * @param success whether the command was successful
     * @param message the message to display
     * @param status the operational status of the robot
     */
    public CommandResult(boolean success, String message, OperationalStatus status) {
        this.success = success;
        this.message = message;
        this.status = status;
    }

    /**
     * Constructor for the CommandResult class.
     *
     * @param success whether the command was successful
     * @param message the message to display
     */
    public CommandResult(boolean success, String message) {
        this(success,message,OperationalStatus.NORMAL);
    }

    /**
     * Factory method to create a successful CommandResult.
     */
    public static CommandResult success(String message) {
        return new CommandResult(true,message);
    }

    /**
     * Essentail getters
     */

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public OperationalStatus getStatus() {
        return status;
    }
}
