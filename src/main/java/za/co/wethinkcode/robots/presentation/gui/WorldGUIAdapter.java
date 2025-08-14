package za.co.wethinkcode.robots.presentation.gui;

import za.co.wethinkcode.robots.domain.observer.WorldObserver;
import za.co.wethinkcode.robots.domain.world.World;
import za.co.wethinkcode.robots.presentation.presenter.WorldPresenter;
import za.co.wethinkcode.robots.presentation.view.WorldView;

public class WorldGUIAdapter implements WorldObserver {
    private final WorldPresenter presenter;
    private final WorldView view;

    public WorldGUIAdapter(World world){
        this.view = new WorldView();
        this.presenter = new WorldPresenter(view);
        this.presenter.initialize(world);
    }

    @Override
    public void  onWorldUpdated(World world){
        presenter.onWorldUpdated(world);
    }
}
