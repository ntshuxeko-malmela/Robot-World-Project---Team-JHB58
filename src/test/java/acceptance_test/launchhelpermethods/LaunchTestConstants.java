package acceptance_test.launchhelpermethods;

/**
 * Constants for launch acceptance tests
 */
public class LaunchTestConstants {

    public static final String SOLDIER_TYPE = "soldier";
    public static final String SNIPER_TYPE = "sniper";
    public static final String HITBOT_TYPE = "hitbot";
    public static final String WALKER_TYPE = "walker";  // Added this line

    public static final String TEST_ROBOT_NAME = "LaunchTestBot";
    public static final String LAUNCH_SUCCESS_MESSAGE_FORMAT = "Robot '%s' of type '%s' launched.";
    public static final String DUPLICATE_NAME_ERROR = "Robot with name '%s' already exists in the world.";
    public static final String CAPACITY_ERROR = "World has reached maximum capacity. Cannot launch more robots.";

    // Robot type properties
    public static final int SOLDIER_MAX_SHOTS = 3;
    public static final int SOLDIER_MAX_SHIELDS = 3;
    public static final int SNIPER_MAX_SHOTS = 1;
    public static final int SNIPER_MAX_SHIELDS = 1;
    public static final int HITBOT_MAX_SHOTS = 4;
    public static final int HITBOT_MAX_SHIELDS = 5;

    // Default robot properties
    public static final String DEFAULT_ROBOT_STATUS = "NORMAL";
    public static final String DEFAULT_ROBOT_DIRECTION = "NORTH";

    public static final String ROBOT_FIELD = "robot";
    public static final String COMMAND_FIELD = "command";
    public static final String ARGUMENTS_FIELD = "arguments";
    public static final String RESULT_FIELD = "result";
    public static final String DATA_FIELD = "data";
    public static final String STATE_FIELD = "state";
    public static final String MESSAGE_FIELD = "message";
    public static final String POSITION_FIELD = "position";
    public static final String MAKE_FIELD = "make";
    public static final String DIRECTION_FIELD = "direction";
    public static final String SHIELDS_FIELD = "shields";
    public static final String SHOTS_FIELD = "shots";
    public static final String STATUS_FIELD = "status";

    public static final String SUCCESS_RESULT = "OK";
    public static final String ERROR_RESULT = "ERROR";
    public static final String LAUNCH_COMMAND = "launch";

}
