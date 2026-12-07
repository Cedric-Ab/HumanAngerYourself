package ch.zhaw.it.pm.humanangeryourself.api;

import ch.zhaw.it.pm.humanangeryourself.api.action.Action;
import ch.zhaw.it.pm.humanangeryourself.api.action.InvalidActionException;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.GameSnapshot;

/**
 * The game service is the interface between the UI and the domain logic.
 * <p>
 * This interface is required, because the UI and the domain logic may or may not
 * live on different machines. The UI only depends on this interface, so local and
 * remote implementations are interchangeable.
 */
public interface GameService {
    /**
     * Submits an action for the player who currently has to decide.
     *
     * @param action action to submit; must not be {@code null}
     * @throws InvalidActionException if there is no current decider or the action is not allowed in the current game
     *                                state
     */
    void submit(Action action);

    /**
     * Registers a listener that will be informed about game state changes.
     * <p>
     * Repeated registrations of the same listener are distinct registrations and are each notified.
     *
     * @param listener object to be informed about changes; must not be {@code null}
     */
    void addListener(GameListener listener);

    /**
     * Returns a snapshot representing the current game state.
     *
     * @return the latest snapshot, never {@code null}
     */
    GameSnapshot getSnapshot();
}
