package ch.zhaw.it.pm.humanangeryourself.domain.game.phase;

import ch.zhaw.it.pm.humanangeryourself.api.action.Action;
import ch.zhaw.it.pm.humanangeryourself.api.action.InvalidActionException;
import ch.zhaw.it.pm.humanangeryourself.api.action.Roll;
import ch.zhaw.it.pm.humanangeryourself.domain.game.Game;
import ch.zhaw.it.pm.humanangeryourself.domain.model.Player;

import java.util.List;

/**
 * Game Phase where a player rolls again.
 * <p>
 * Always continues with the choose move phase (where the actual rolling happens).
 * <p>
 * The purpose of this phase is to force the player to press the button "Roll" again,
 * rather than automatically rolling the die again, because that would be unintuitive.
 * </p>
 */
public class RollAgainPhase extends GamePhaseBase {
    /**
     * Creates a new instance of a game phase associated with the specified game.
     *
     * @param game the game instance this phase belongs to; must not be {@code null}
     */
    public RollAgainPhase(Game game) {
        super(game);
    }

    /**
     * Offers the player the option to roll the die.
     *
     * @return a wait outcome for the player's decision
     */
    @Override
    public PhaseOutcome process() {
        setDecisionInfo(getCurrentPlayer(), List.of(new Roll()));
        return new PhaseOutcome.Wait();
    }

    /**
     * Validates the input and moves on to the {@link ChooseMovePhase}.
     *
     * @param player the player making the action; must not be {@code null} and must be the decision maker
     * @param action the action taken by the player; must not be {@code null} and must be an available {@link Roll}
     * @return a transition to the next phase
     * @throws InvalidActionException if the player or action is not allowed in this phase
     */
    @Override
    public PhaseOutcome handle(Player player, Action action) {
        validatePlayer(player);
        validateAction(action);

        return new PhaseOutcome.Transition(new ChooseMovePhase(getGame()));
    }
}
