package za.co.wethinkcode.robots.presentation.interfaces;

import za.co.wethinkcode.robots.infrastructure.interfaces.CommandPresenter;

/**
 * Presentation layer interface for server command processing
 * This extends the infrastructure interface to maintain compatibility
 */
public interface ServerCommandPresenter extends CommandPresenter {
    // Inherits processCommand methods from CommandPresenter
    // Can add presentation-specific methods here if needed
}
