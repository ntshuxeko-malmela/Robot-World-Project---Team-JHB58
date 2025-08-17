package za.co.wethinkcode.robots.presentation.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * Utility class to format JSON responses from the server into human-readable strings.
 * <p>
 * This includes showing robot state, messages, objects seen, orientation, and
 * special cases such as REPAIR or RELOAD mode.
 */
public class ResponseFormatter {

    /**
     * Formats the server response into a human-readable string.
     *
     * @param response JSON object returned from the server.
     * @return Formatted string representation of the response.
     */
    public static String formatResponse(JsonObject response) {
        String output = "< Server Response:\n";
        String result = response.has("result") ? response.get("result").getAsString() : "unknown";
        output += "  Result: " + result + "\n";

        if (response.has("data")) {
            output += showData(response.getAsJsonObject("data"));
        }

        if (response.has("state")) {
            output += showState(response.getAsJsonObject("state"));

            String stateStr = response.get("state").toString();
            if (stateStr.contains("REPAIR")) {
                output += "\n ROBOT IS IN REPAIR MODE: COMMANDS CAN NOT BE TYPED OR PROCESSED\n";
                return output;
            } else if (stateStr.contains("RELOAD")) {
                output += "\n ROBOT IS IN RELOAD MODE: COMMANDS CAN NOT BE TYPED OR PROCESSED\n";
                return output;
            }
        }

        return output;
    }

    /**
     * Formats the response and appends a prompt for the user to enter a command.
     *
     * @param response JSON object returned from the server.
     * @param robotName Name of the robot to display in the prompt.
     * @return Formatted response with prompt.
     */
    public static String formatResponseWithPrompt(JsonObject response, String robotName) {
        return formatResponse(response) + robotName + " > Enter command: ";
    }

    /**
     * Formats the response for displaying on the client-side console.
     *
     * @param response JSON object returned from the server.
     * @return Formatted client response string.
     */
    public static String formatServerResponse(JsonObject response) {
        String output = "\n< Client Response:\n";
        String result = response.has("result") ? response.get("result").getAsString() : "unknown";
        output += "  Result: " + result + "\n";

        if (response.has("data")) {
            output += showData(response.getAsJsonObject("data"));
        }

        if (response.has("state")) {
            output += showState(response.getAsJsonObject("state"));
        }
        output += "Server Command> ";

        return output;
    }

    /**
     * Converts the "data" JSON object into a readable string.
     *
     * @param data JSON object containing data fields.
     * @return Formatted string for the data section.
     */
    private static String showData(JsonObject data) {
        String output = "";

        if (data.has("message")) {
            output += "  Message: " + data.get("message").getAsString() + "\n";
            if (data.get("message").getAsString().contains("Hit")) {
                output += showHitState(data);
            }
        }

        if (data.has("orientation")) {
            output += "  Orientation: " + data.get("orientation").getAsString() + "\n";
        }

        if (data.has("objects")) {
            output += showObjects(data.getAsJsonArray("objects"));
        }

        return output;
    }

    /**
     * Converts a JSON array of objects seen into a readable string.
     *
     * @param objects JSON array containing objects seen by the robot.
     * @return Formatted string for the objects section.
     */
    private static String showObjects(JsonArray objects) {
        String output = "  Objects Seen:\n";

        if (objects.size() == 0) {
            output += "    - Nothing detected.\n";
        } else {
            for (JsonElement el : objects) {
                JsonObject obj = el.getAsJsonObject();
                output += showSingleObject(obj);
            }
        }

        return output;
    }

    /**
     * Converts a single object JSON into a readable string with type, direction, and distance.
     *
     * @param obj JSON object representing a single object.
     * @return Formatted string for a single object.
     */
    private static String showSingleObject(JsonObject obj) {
        String type = obj.has("type") ? obj.get("type").getAsString() : "unknown";
        String dir = obj.has("direction") ? obj.get("direction").getAsString() : "unknown";
        int dist = obj.has("distance") ? obj.get("distance").getAsInt() : -1;

        String description = type;
        if (type.equals("OBSTACLE") && obj.has("obstacle_type")) {
            description += " (" + obj.get("obstacle_type").getAsString() + ")";
        } else if (type.equals("ROBOT") && obj.has("name")) {
            description += " (" + obj.get("name").getAsString() + ")";
        }

        String result = "    - " + description + " [Direction: " + dir + ", Distance: ";
        if (dist == 0) {
            result += dir + " YOU ARE ON THE EDGE BE CAREFUL!";
        } else {
            result += dist;
        }
        result += "]\n";
        return result;
    }

    /**
     * Displays robot state if a hit occurred.
     *
     * @param data JSON object containing state and robot info.
     * @return Formatted string for hit state.
     */
    private static String showHitState(JsonObject data) {
        if (data.has("state") && data.has("robot")) {
            return showState(data.getAsJsonObject("state"), data.get("robot").getAsString());
        }
        return "";
    }

    /**
     * Formats the robot state without specifying a robot name.
     *
     * @param state JSON object containing state information.
     * @return Formatted state string.
     */
    public static String showState(JsonObject state) {
        return showState(state, null);
    }

    /**
     * Formats the robot state with an optional robot name.
     *
     * @param state JSON object containing state information.
     * @param robotName Optional robot name for display.
     * @return Formatted state string.
     */
    public static String showState(JsonObject state, String robotName) {
        String output = "";

        if (robotName != null) {
            output += "  State of robot " + robotName + ":\n";
        } else {
            output += "  State:\n";
            if (state.has("name")) {
                output += "    - Name: " + state.get("name").getAsString() + "\n";
            }
        }

        output += "    - Position: " + getValue(state, "position") + "\n";
        output += "    - Make: " + getValue(state, "make") + "\n";
        output += "    - Direction: " + getValue(state, "direction") + "\n";
        output += "    - Shields: " + getValue(state, "shields") + "\n";
        output += "    - Shots: " + getValue(state, "shots") + "\n";

        if (state.has("status") && !state.get("status").getAsString().equals("DEAD")) {
            output += "    - Status: " + getValue(state, "status") + "\n";
        }

        return output;
    }

    /**
     * Retrieves a field value from a JSON object, returning "unknown" if absent.
     *
     * @param obj JSON object.
     * @param field Field name to retrieve.
     * @return Field value as string or "unknown".
     */
    private static String getValue(JsonObject obj, String field) {
        if (!obj.has(field)) {
            return "unknown";
        }

        JsonElement element = obj.get(field);
        if (element.isJsonArray()) {
            return element.toString();
        } else {
            return element.getAsString();
        }
    }
}
