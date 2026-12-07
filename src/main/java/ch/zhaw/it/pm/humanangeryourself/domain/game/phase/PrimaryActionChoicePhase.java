package ch.zhaw.it.pm.humanangeryourself.domain.game.phase;

import ch.zhaw.it.pm.humanangeryourself.api.action.Action;
import ch.zhaw.it.pm.humanangeryourself.api.action.Gamble;
import ch.zhaw.it.pm.humanangeryourself.api.action.InvalidActionException;
import ch.zhaw.it.pm.humanangeryourself.api.action.Roll;
import ch.zhaw.it.pm.humanangeryourself.domain.game.Game;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

import java.util.List;

/**
 * Game phase at the start of a turn, in which the current player chooses between rolling the die
 * and gambling.
 * <p>
 * Rolling continues with the {@link ChooseMovePhase}, gambling with the {@link GamblingPhase}.
 */
public class PrimaryActionChoicePhase extends GamePhaseBase {
    /**
     * Creates a new instance of a game phase associated with the specified game.
     *
     * @param game the game instance this phase belongs to; must not be {@code null}
     */
    public PrimaryActionChoicePhase(Game game) {
        super(game);
    }

    /**
     * Offers the current player the choice between {@link Roll} and {@link Gamble}.
     *
     * @return a wait outcome while the player decides
     */
    @Override
    public PhaseOutcome process() {
        setDecisionInfo(getCurrentPlayer(), List.of(new Roll(), new Gamble()));
        return new PhaseOutcome.Wait();
    }

    /**
     * Handles the player's choice and moves on to the matching phase.
     *
     * @param player the player who made the decision; must not be {@code null}; must be the decision maker
     * @param action the chosen action; must not be {@code null}; must be either {@link Roll} or {@link Gamble}
     * @return a transition to {@link ChooseMovePhase} after a roll, or {@link GamblingPhase} after a gamble
     * @throws InvalidActionException if the player or action is not allowed in this phase
     * @throws IllegalStateException if the available action list contains an unsupported action
     */
    @Override
    public PhaseOutcome handle(Player player, Action action) {
        validatePlayer(player);
        validateAction(action);

        GamePhase nextPhase = switch (action) {
            case Roll ignored -> new ChooseMovePhase(getGame());
            case Gamble ignored -> new GamblingPhase(getGame());
            default -> throw new IllegalStateException("Unexpected available action type: " + action.getClass().getName());
        };

        return new PhaseOutcome.Transition(nextPhase);
    }
}
