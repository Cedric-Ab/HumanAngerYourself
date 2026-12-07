package ch.zhaw.it.pm.humanangeryourself.domain.game.phase;

import ch.zhaw.it.pm.humanangeryourself.api.action.Action;
import ch.zhaw.it.pm.humanangeryourself.api.action.InvalidActionException;
import ch.zhaw.it.pm.humanangeryourself.api.snapshot.DecisionInfo;
import ch.zhaw.it.pm.humanangeryourself.domain.game.Game;
import ch.zhaw.it.pm.humanangeryourself.domain.game.Turn;
import ch.zhaw.it.pm.humanangeryourself.domain.logic.Economy;
import ch.zhaw.it.pm.humanangeryourself.domain.logic.GamblingRules;
import ch.zhaw.it.pm.humanangeryourself.domain.logic.MovementRules;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Board;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Tile;

import java.util.List;
import java.util.Objects;

/**
 * An abstract base class for game phases, providing common functionality for processing phases.
 * <p>
 * Common functionality includes managing the game instance,
 * handling decision information, and validating player actions.
 */
public abstract class GamePhaseBase implements GamePhase {

    private final Game game;

    private DecisionInfo decisionInfo;

    /**
     * Creates a new instance of a game phase associated with the specified game.
     *
     * @param game the game instance this phase belongs to; must not be {@code null}
     */
    public GamePhaseBase(Game game) {
        this.game = Objects.requireNonNull(game, "game must not be null");
    }

    /**
     * Returns the game instance associated with this game phase.
     *
     * @return the game instance
     */
    protected Game getGame() {
        return game;
    }

    // region Convenience methods for subclasses

    /**
     * Returns the MovementRules instance associated with the game.
     *
     * @return the MovementRules instance
     */
    protected MovementRules getMovementRules() {
        return getGame().getMovementRules();
    }

    /**
     * Returns the GamblingRules instance associated with the game.
     *
     * @return the GamblingRules instance
     */
    protected GamblingRules getGamblingRules() {
        return getGame().getGamblingRules();
    }

    /**
     * Returns the Economy instance associated with the game.
     *
     * @return the Economy instance
     */
    protected Economy getEconomy() {
        return getGame().getEconomy();
    }

    /**
     * Returns the Board instance associated with the game.
     *
     * @return the Board instance
     */
    protected Board getBoard() {
        return getGame().getBoard();
    }

    /**
     * Returns the Tile instance associated with the specified tile ID in the game.
     *
     * @param tileId the ID of the tile to retrieve
     * @return the Tile instance corresponding to the specified tile ID
     * @throws IllegalArgumentException if no tile has this ID
     * @see Board#getTileById(int)
     */
    protected Tile getTileById(int tileId) {
        return getBoard().getTileById(tileId);
    }

    /**
     * Returns the Turn instance associated with the game.
     *
     * @return the Turn instance
     */
    protected Turn getTurn() {
        return getGame().getTurn();
    }

    /**
     * Returns the current player whose turn it is in the game.
     *
     * @return the current player
     */
    protected Player getCurrentPlayer() {
        return getTurn().getPlayer();
    }

    // endregion

    /**
     * Returns the decision information the player must make in this game phase.
     *
     * @return the decision information for the current game phase
     * @throws IllegalStateException if the decision information has not been set for this game phase
     */
    public DecisionInfo getDecision() {
        if (decisionInfo == null) {
            throw new IllegalStateException("Decision information has not been set for this game phase." +
                    "Ensure that process() has been called before calling getDecision().");
        }
        return decisionInfo;
    }

    /**
     * Sets the decision information for the current game phase.
     * <p>
     * Use this to create the {@code DecisionInfo} object in {@link GamePhase#process()} and set it for this game phase.
     *
     * @param decisionInfo the decision information to be set for this game phase; must not be {@code null}
     */
    protected void setDecisionInfo(DecisionInfo decisionInfo) {
        this.decisionInfo = Objects.requireNonNull(decisionInfo, "decisionInfo must not be null");
    }

    /**
     * Sets the decision information for the current game phase using the provided player and available actions.
     *
     * @param player           the player for which the decision information is relevant; must not be {@code null}
     * @param availableActions the available actions; must not be {@code null}; must not contain {@code null} elements
     * @see DecisionInfo
     */
    protected void setDecisionInfo(Player player, List<? extends Action> availableActions) {
        Objects.requireNonNull(player, "player must not be null");
        Objects.requireNonNull(availableActions, "availableActions must not be null");
        setDecisionInfo(new DecisionInfo(player.getColor(), availableActions));
    }

    /**
     * Checks if the provided action is illegal in the context of this game phase.
     *
     * @param action the action to be checked for legality; must not be {@code null}
     * @return true if the action is illegal, false otherwise
     * @throws IllegalStateException if decision information has not been set for this phase
     */
    protected boolean isIllegalAction(Action action) {
        Objects.requireNonNull(action, "action must not be null");
        return !getDecision().availableActions().contains(action);
    }

    /**
     * Validates that the provided action is a possible action in the context of this game phase.
     *
     * @param action the action to be validated; must not be {@code null}
     * @throws InvalidActionException if the provided action is illegal in this game phase
     * @throws IllegalStateException if decision information has not been set for this phase
     */
    protected void validateAction(Action action) {
        if (isIllegalAction(action)) {
            throw new InvalidActionException(action, "Action is not available in this phase.");
        }
    }

    /**
     * Validates that the provided player is the one associated with the current decision in this game phase.
     *
     * @param player the player to be validated; must not be {@code null}
     * @throws InvalidActionException if the provided player is not the one associated with the current decision
     * @throws IllegalStateException if decision information has not been set for this phase
     */
    protected void validatePlayer(Player player) {
        Objects.requireNonNull(player, "player must not be null");
        if (!getDecision().decider().equals(player.getColor())) {
            throw new InvalidActionException(player,
                    "Only the player associated with this decision can perform actions in this phase.");
        }
    }
}
