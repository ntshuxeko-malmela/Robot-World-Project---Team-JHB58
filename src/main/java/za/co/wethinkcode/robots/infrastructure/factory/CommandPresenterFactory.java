package za.co.wethinkcode.robots.infrastructure.factory;

import za.co.wethinkcode.robots.infrastructure.interfaces.CommandPresenter;

/**
 * Infrastructure factory interface
 * This keeps the factory pattern within the infrastructure layer
 */
public interface CommandPresenterFactory {
    CommandPresenter createCommandPresenter(int port, int width, int height, String obstacle);
}
