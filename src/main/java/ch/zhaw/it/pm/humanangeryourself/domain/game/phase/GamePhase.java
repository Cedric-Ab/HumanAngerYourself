package ch.zhaw.it.pm.humanangeryourself.domain.game.phase;

import ch.zhaw.it.pm.humanangeryourself.api.action.Action;
import ch.zhaw.it.pm.humanangeryourself.api.action.InvalidActionException;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.DecisionInfo;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

import org.jetbrains.annotations.NotNull;

/**
 * Represents a phase in the game, which can be processed, provide decision information, and handle player actions.
 * <p>
 * Subclasses of this interface should implement the specific behavior for each game phase,
 * including processing the phase, providing decision information, and handling player actions.
 */
public interface GamePhase {
    /**
     * Processes the current game phase up to potentially required user input.
     *
     * @return the outcome of processing the game phase,
     *         which may indicate that user input is required or that the phase has been completed
     */
    @NotNull PhaseOutcome process();

    /**
     * Returns the decision information the player must make in this game phase.
     *
     * @return the decision information for the current game phase
     */
    @NotNull DecisionInfo getDecision();

    /**
     * Handles the player's action.
     *
     * @param player the player making the action
     * @param action the action taken by the player
     * @return the outcome of handling the player's action,
     *         which may indicate the next game phase or any other relevant information
     * @throws InvalidActionException if the action is invalid for the current game phase
     */
    @NotNull PhaseOutcome handle(Player player, Action action);
}
