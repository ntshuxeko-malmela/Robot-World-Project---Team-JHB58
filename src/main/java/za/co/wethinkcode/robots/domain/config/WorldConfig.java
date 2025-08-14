package za.co.wethinkcode.robots.domain.config;

public class WorldConfig {
    private boolean enableGUI;
    private String obstacleSpec;
    private boolean hasObstacle;
    private int ObstacleX;
    private int ObstacleY;

    public WorldConfig(){
        this.enableGUI = false;
        this.obstacleSpec = "none";
        this.hasObstacle = false;
        this.ObstacleX = 0;
        this.ObstacleY = 0;
    }

    public WorldConfig(boolean enableGUI,String obstacleSpec){
        this.enableGUI = enableGUI;
        this.obstacleSpec = obstacleSpec;
        this.hasObstacle = false;
        this.ObstacleX = 0;
        this.ObstacleY = 0;
    }

    public boolean isEnableGUI() {
        return enableGUI;
    }

    public void setEnableGUI(boolean enableGUI) {
        this.enableGUI = enableGUI;
    }

    public String getObstacleSpec() {
        return obstacleSpec;
    }

    public void setObstacleSpec(String obstacleSpec) {
        this.obstacleSpec = obstacleSpec;
    }

    public boolean isHasObstacle() {
        return hasObstacle;
    }

    public void setHasObstacle(boolean hasObstacle) {
        this.hasObstacle = hasObstacle;
    }

    public int getObstacleX() {
        return ObstacleX;
    }

    public void setObstacleX(int obstacleX) {
        ObstacleX = obstacleX;
    }

    public int getObstacleY() {
        return ObstacleY;
    }

    public void setObstacleY(int obstacleY) {
        ObstacleY = obstacleY;
    }

    @Override
    public String toString() {
        return "WorldConfig{" +
                "enableGUI=" + enableGUI +
                ", obstacleSpec='" + obstacleSpec + '\'' +
                ", hasObstacle=" + hasObstacle +
                ", ObstacleX=" + ObstacleX +
                ", ObstacleY=" + ObstacleY +
                '}';
    }
}
