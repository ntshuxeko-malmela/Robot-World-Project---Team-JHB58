public class FireRequestFactory {
    public static JsonObject createLaunchRequest(String type, String name) {
        JsonObject request = new JsonObject();
        request.addProperty("robot", name);
        request.addProperty("command", "launch");
        JsonObject args = new JsonObject();
        args.addProperty("robotType", type);
        request.add("arguments", args);
        return request;
    }

    public static JsonObject createSetShieldRequest(String robotName, int shields) {
        JsonObject request = new JsonObject();
        request.addProperty("robot", robotName);
        request.addProperty("command", "set-shield");
        JsonObject args = new JsonObject();
        args.addProperty("value", shields);
        request.add("arguments", args);
        return request;
    }

    public static JsonObject createFireRequest(String shooterName) {
        JsonObject request = new JsonObject();
        request.addProperty("robot", shooterName);
        request.addProperty("command", "fire");
        return request;
    }

    public static JsonObject createExpectedHitResponse(String shooter, String target) {
        JsonObject response = new JsonObject();
        response.addProperty("result", "OK");

        JsonObject data = new JsonObject();
        data.addProperty("message", "Hit");
        data.addProperty("robot", target);
        data.addProperty("quit", "Robot " + target + " has been destroyed.");
        response.add("data", data);

        return response;
    }
}
