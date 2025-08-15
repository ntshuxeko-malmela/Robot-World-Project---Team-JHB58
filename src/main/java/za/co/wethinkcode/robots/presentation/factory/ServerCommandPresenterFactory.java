package za.co.wethinkcode.robots.presentation.factory;

import za.co.wethinkcode.robots.infrastructure.factory.CommandPresenterFactory;
import za.co.wethinkcode.robots.presentation.interfaces.ServerCommandPresenter;
import za.co.wethinkcode.robots.infrastructure.interfaces.CommandPresenter;

/**
 * Presentation factory interface that extends infrastructure factory
 * This maintains proper dependency flow where presentation can depend on infrastructure
 */
public interface ServerCommandPresenterFactory extends CommandPresenterFactory {

    @Override
    default CommandPresenter createCommandPresenter(int port, int width, int height, String obstacle) {
        return createServerCommandPresenter(port, width, height, obstacle);
    }

    ServerCommandPresenter createServerCommandPresenter(int port, int width, int height, String obstacle);
}
