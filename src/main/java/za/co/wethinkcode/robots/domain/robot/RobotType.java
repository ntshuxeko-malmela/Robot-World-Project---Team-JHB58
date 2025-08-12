package za.co.wethinkcode.robots.domain.robot;

public enum RobotType {
    SNIPER, SOLDIER, HITBOT;

    /**
     * Gets the default number of shields for the robot type.
     * @return The default number of shields.
     */
    public int getDefaultShields() {
        return switch (this) {
            case SNIPER -> 1;
            case SOLDIER -> 3;
            case HITBOT -> 5;
        };
    }

    /**
     * Gets the default number of shots for the robot type.
     * @return The default number of shots.
     */
    public int getDefaultShots() {
        return switch (this) {
            case SNIPER -> 5;
            case SOLDIER -> 3;
            case HITBOT -> 5;
        };
    }

    /**
     * Converts a string to a RobotType enum.
     * @param type The string representation of the robot type.
     * @return The corresponding RobotType enum.
     */
    public static RobotType fromString(String type) {
        return switch (type.toLowerCase()) {
            case "sniper" -> SNIPER;
            case "soldier" -> SOLDIER;
            case "hitbot" -> HITBOT;
            default -> HITBOT;
        };
    }
}
