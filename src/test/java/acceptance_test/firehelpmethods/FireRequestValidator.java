public class FireResponseValidator {

    public static void validateFireResponse(JsonObject actual, String expectedMessage) {
        assert actual.get("result").getAsString().equals("OK");
        JsonObject data = actual.getAsJsonObject("data");
        assert data.get("message").getAsString().equals(expectedMessage);
    }

    public static void validateTargetDestroyed(JsonObject response, String targetName) {
        JsonObject data = response.getAsJsonObject("data");
        assert data.has("quit");
        assert data.get("quit").getAsString().contains("Robot " + targetName + " has been destroyed.");
    }

    public static void validateFireOutput(String output, String expected) {
        assert output.contains(expected);
    }
}
