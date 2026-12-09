package ch.zhaw.it.pm.humanangeryourself.api.action;

import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

/**
 * Thrown when an action is submitted that is not allowed in the current game state.
 */
public class InvalidActionException extends RuntimeException {

    /** The player who submitted the invalid action. */
    private final Player player;
    /** The action that caused the exception. */
    private final Action action;

    /**
     * Creates a new exception.
     *
     * @param player  the player who submitted the invalid action, or {@code null} if unknown or not applicable
     * @param action  the invalid action, or {@code null} if not available
     * @param message detail message, or {@code null} if no detail is available
     */
    public InvalidActionException(Player player, Action action, String message) {
        super(message);
        this.player = player;
        this.action = action;
    }

    /**
     * Creates a new exception.
     *
     * @param action  the invalid action, or {@code null} if not available
     * @param message detail message, or {@code null} if no detail is available
     */
    public InvalidActionException(Action action, String message) {
        this(null, action, message);
    }

    /**
     * Creates a new exception.
     *
     * @param player  the player who submitted the invalid action, or {@code null} if unknown or not applicable
     * @param message detail message, or {@code null} if no detail is available
     */
    public InvalidActionException(Player player, String message) {
        this(player, null, message);
    }

    /**
     * Creates a new exception.
     *
     * @param message detail message, or {@code null} if no detail is available
     */
    public InvalidActionException(String message) {
        this(null, null, message);
    }

    /**
     * Returns the player who submitted the invalid action.
     *
     * @return the player who submitted the invalid action, or {@code null} if not applicable
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Returns the action that caused the exception.
     *
     * @return the invalid action, or {@code null} if not applicable
     */
    public Action getAction() {
        return action;
    }
}
