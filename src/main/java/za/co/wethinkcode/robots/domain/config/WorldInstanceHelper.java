package za.co.wethinkcode.robots.domain.config;

public class WorldInstanceHelper {

    public static WorldConfig createWorldConfig(String obstacleSpec) {
        // Disable GUI in headless environments or test mode
        boolean enableGUI = !java.awt.GraphicsEnvironment.isHeadless() &&
                           !Boolean.parseBoolean(System.getProperty("test.mode", "false"));
        WorldConfig config = new WorldConfig(enableGUI,obstacleSpec);

        if (obstacleSpec != null && !obstacleSpec.equalsIgnoreCase("none")){
            try {
                String[] coordinates = obstacleSpec.split(",");
                if (coordinates.length == 2){
                    int x = Integer.parseInt(coordinates[0]);
                    int y = Integer.parseInt(coordinates[1]);
                    config.setObstacleX(x);
                    config.setObstacleY(y);
                    config.setHasObstacle(true);
                }
            }catch (NumberFormatException e){
                System.err.println("Invalid obstacle coordinates");
                config.setHasObstacle(false);
            }
        }
        return config;
    }
}
