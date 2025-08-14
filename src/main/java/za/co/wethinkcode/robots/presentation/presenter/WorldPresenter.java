package za.co.wethinkcode.robots.presentation.presenter;

import za.co.wethinkcode.robots.domain.observer.WorldObserver;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.presentation.model.WorldDisplayModel;
import za.co.wethinkcode.robots.presentation.view.WorldView;

public class WorldPresenter implements WorldObserver {
    private final WorldView view;
    private WorldDisplayModel currentModel;

    public WorldPresenter(WorldView view){
        this.view = view;
    }

    public void initialize(World world){
        this.currentModel = createDisplayModel(world);
        view.initialize(currentModel);
    }

    @Override
    public void onWorldUpdated(World world){
        this.currentModel = createDisplayModel(world);
        view.render(currentModel);
    }

    private WorldDisplayModel createDisplayModel(World world){
        int width = world.getBOTTOM_RIGHT().getX() + 1;
        int height = world.getBOTTOM_RIGHT().getY() + 1;

        return new WorldDisplayModel(width,height,world.getRobots(),world.getObstacles());
    }
}
