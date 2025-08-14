package za.co.wethinkcode.robots.domain.services;

public class ServerCommandDomainService {
    private final int port;
    private final int width;
    private final int height;
    private final String obstacle;

    public ServerCommandDomainService(int port, int width, int height, String obstacle) {
        this.port = port;
        this.width = width;
        this.height = height;
        this.obstacle = obstacle;
    }

    public String processCommand(String command){
        switch (command.toLowerCase().trim()){
            case "status":
                return "Status";
        }
    }
}
