package za.co.wethinkcode.robots.presentation.view;

import javax.swing.*;
import java.net.URL;

public class WorldImageLoader {
    private final ImageIcon waterIcon;
    private final ImageIcon mountainIcon;
    private final ImageIcon pitIcon;
    private final ImageIcon[] robotsAvatars;

    public WorldImageLoader(){
        this.waterIcon = loadImage("/water.png");
        this.mountainIcon = loadImage("/mountain.png");
        this.pitIcon = loadImage("/pit.png");
        this.robotsAvatars = new ImageIcon[]{
                loadImage("/robot_2.png"),
                loadImage("/robot_3.png"),
                loadImage("/robot_4.png"),
                loadImage("/robot_5.png"),
        };
    }

    private ImageIcon loadImage(String path){
        try {
            URL imageUrl = getClass().getResource(path);
            if (imageUrl != null){
                return new ImageIcon(imageUrl);
            } else {
                System.err.println("Error loading image");
                return createPlaceholderIcon();
            }
        } catch (Exception e){
            System.err.println("Error loading image");
            return createPlaceholderIcon();
        }
    }

    private ImageIcon createPlaceholderIcon(){
        return new ImageIcon();
    }

    public ImageIcon getWaterIcon() {
        return waterIcon;
    }

    public ImageIcon getMountainIcon() {
        return mountainIcon;
    }

    public ImageIcon getPitIcon() {
        return pitIcon;
    }

    public ImageIcon[] getRobotsAvatars() {
        return robotsAvatars.clone();
    }
}
