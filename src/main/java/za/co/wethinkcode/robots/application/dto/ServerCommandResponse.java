package za.co.wethinkcode.robots.application.dto;

/**
 * Data Transfer Object for server command responses
 */
public class ServerCommandResponse {
    private final boolean success;
    private final String message;
    private final String data;

    public ServerCommandResponse(boolean success, String message, String data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public ServerCommandResponse(boolean success, String message) {
        this(success, message, null);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getData() {
        return data;
    }

    @Override
    public String toString() {
        if (data != null && !data.isEmpty()) {
            return message + "\n" + data;
        }
        return message;
    }
}
